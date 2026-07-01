from typing import List, Dict, Callable
from langchain_core.documents import Document
from langchain_core.embeddings import Embeddings
import chromadb
import re

from app.core.config import get_settings

settings = get_settings()

class VectorStore:
    def __init__(self, embeddings: Embeddings):
        self.embeddings = embeddings
        
        # 测试嵌入维度
        test_embedding = self.embeddings.embed_query("测试")
        self.embedding_dim = len(test_embedding)
        print(f"DEBUG: Embedding dimension: {self.embedding_dim}")
        
        # 使用内存模式
        self.client = chromadb.Client()
        
        # 删除所有旧的collections
        collections = self.client.list_collections()
        for coll in collections:
            self.client.delete_collection(name=coll.name)
            print(f"DEBUG: Deleted existing collection: {coll.name}")
        
        # 创建新的collection（不指定嵌入函数，我们手动处理嵌入）
        self.collection = self.client.create_collection(
            name=settings.CHROMA_COLLECTION_NAME,
            metadata={"description": "RAG文档向量库"}
        )
        print(f"DEBUG: Created new collection: {settings.CHROMA_COLLECTION_NAME}")

    def add_documents(self, documents: List[Document]) -> int:
        if not documents:
            return 0
        
        texts = [doc.page_content for doc in documents]
        metadatas = [doc.metadata for doc in documents]
        ids = [f"{doc.metadata['doc_id']}_{doc.metadata['chunk_id']}" for doc in documents]
        
        # 显式生成嵌入向量
        embeddings = self.embeddings.embed_documents(texts)
        print(f"DEBUG: Generated embeddings with dimension: {len(embeddings[0]) if embeddings else 0}")
        
        # 显式传入嵌入向量
        self.collection.add(
            documents=texts,
            metadatas=metadatas,
            ids=ids,
            embeddings=embeddings
        )
        
        count = self.collection.count()
        print(f"DEBUG: Added {len(documents)} documents, total in collection: {count}")
        return len(documents)

    def _extract_article_numbers(self, query: str) -> List[str]:
        """从查询中提取条款号"""
        article_nums = []
        
        # 匹配"第一条"、"第二条"等中文数字格式
        chinese_pattern = r'第([\u4e00-\u9fa5]+)条'
        chinese_matches = re.findall(chinese_pattern, query)
        article_nums.extend(chinese_matches)
        
        # 匹配"第1条"、"第143条"等阿拉伯数字格式
        arabic_pattern = r'第(\d+)条'
        arabic_matches = re.findall(arabic_pattern, query)
        article_nums.extend(arabic_matches)
        
        # 匹配单独的数字（如"143"、"第一百四十三"等）
        number_pattern = r'(?<!\d)(\d{1,4})(?!\d)'
        number_matches = re.findall(number_pattern, query)
        article_nums.extend(number_matches)
        
        return list(set(article_nums))  # 去重

    def _keyword_search(self, article_nums: List[str], doc_id: int) -> List[Dict]:
        """基于条款号进行关键词检索"""
        if not article_nums:
            return []
        
        sources = []
        all_docs = self.collection.get(where={"doc_id": doc_id}, include=["documents", "metadatas"])
        
        for i, content in enumerate(all_docs["documents"]):
            metadata = all_docs["metadatas"][i]
            article_num = metadata.get("article_num", "")
            
            # 检查是否匹配任何条款号
            matched = False
            for num in article_nums:
                # 检查内容中是否包含条款号
                if f"第{num}条" in content or article_num == num:
                    matched = True
                    break
            
            if matched:
                # 关键词匹配给予高分
                sources.append({
                    "content": content,
                    "metadata": metadata,
                    "score": 0.95
                })
        
        print(f"DEBUG: Keyword search found {len(sources)} matching sources")
        return sources

    def search(self, query: str, doc_id: int, top_k: int = None) -> List[Dict]:
        if top_k is None:
            top_k = settings.TOP_K
        
        # 1. 先尝试关键词检索（匹配条款号）
        article_nums = self._extract_article_numbers(query)
        keyword_sources = self._keyword_search(article_nums, doc_id)
        
        # 2. 如果找到关键词匹配，直接返回（优先级更高）
        if keyword_sources:
            print(f"DEBUG: Using keyword search results")
            return keyword_sources[:top_k]
        
        # 3. 如果没有关键词匹配，使用向量检索
        print(f"DEBUG: No keyword match, using vector search")
        
        # 显式生成查询嵌入向量
        query_embedding = self.embeddings.embed_query(query)
        print(f"DEBUG: Query embedding dimension: {len(query_embedding)}")
        
        # 显式传入查询嵌入向量
        results = self.collection.query(
            query_embeddings=[query_embedding],
            n_results=top_k,
            where={"doc_id": doc_id},
            include=["documents", "metadatas", "distances"]
        )
        
        count = self.collection.count()
        print(f"DEBUG: Collection has {count} documents")
        
        sources = []
        if results["documents"] and len(results["documents"][0]) > 0:
            for i in range(len(results["documents"][0])):
                distance = results["distances"][0][i]
                score = 1 - distance
                
                if score >= settings.SCORE_THRESHOLD:
                    sources.append({
                        "content": results["documents"][0][i],
                        "metadata": results["metadatas"][0][i],
                        "score": round(score, 4)
                    })
        
        print(f"DEBUG: Found {len(sources)} matching sources")
        
        # 打印检索到的内容详情
        for i, source in enumerate(sources):
            print(f"DEBUG: Source {i+1}: score={source['score']:.4f}")
            print(f"DEBUG: Content snippet: {source['content'][:100]}...")
        
        return sources

    def delete_by_doc_id(self, doc_id: int) -> int:
        all_ids = self.collection.get(where={"doc_id": doc_id})["ids"]
        if all_ids:
            self.collection.delete(ids=all_ids)
        return len(all_ids)

    def close(self):
        self.client.reset()