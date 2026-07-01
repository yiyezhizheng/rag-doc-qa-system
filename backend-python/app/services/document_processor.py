import os
from typing import List
from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter

from app.core.config import get_settings
from app.utils.file_utils import get_file_extension
from app.utils.text_utils import clean_text

settings = get_settings()

class DocumentProcessor:
    def __init__(self):
        self.text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=settings.CHUNK_SIZE,
            chunk_overlap=settings.CHUNK_OVERLAP,
            separators=settings.CHUNK_SEPARATORS,
            length_function=len
        )

    def load_document(self, file_path: str) -> str:
        """加载文档并提取文本"""
        if not os.path.exists(file_path):
            raise FileNotFoundError(f"文档不存在: {file_path}")
        
        ext = get_file_extension(file_path).lower()
        
        if ext == ".txt":
            return self._load_txt(file_path)
        elif ext == ".pdf":
            return self._load_pdf(file_path)
        else:
            raise ValueError(f"不支持的文件格式: {ext}")

    def _load_txt(self, file_path: str) -> str:
        """加载TXT文件"""
        with open(file_path, "r", encoding="utf-8", errors="ignore") as f:
            return f.read()

    def _load_pdf(self, file_path: str) -> str:
        """加载PDF文件（使用pdfplumber，效果比pypdf好）"""
        import pdfplumber
        text = ""
        with pdfplumber.open(file_path) as pdf:
            for page in pdf.pages:
                page_text = page.extract_text()
                if page_text:
                    text += page_text + "\n\n"
        return text

    def split_text(self, text: str, doc_id: int, filename: str = None) -> List[Document]:
        """将文本分割成块"""
        cleaned_text = clean_text(text)
        chunks = self.text_splitter.split_text(cleaned_text)
        
        documents = []
        for i, chunk in enumerate(chunks):
            if chunk.strip():  # 跳过空块
                doc = Document(
                    page_content=chunk,
                    metadata={
                        "doc_id": doc_id,
                        "chunk_id": i,
                        "filename": filename or "",
                        "source": f"{filename or 'document'}_chunk_{i}"
                    }
                )
                documents.append(doc)
        
        return documents

    def process(self, file_path: str, doc_id: int, filename: str = None) -> List[Document]:
        """完整处理流程：加载→清洗→分块"""
        text = self.load_document(file_path)
        documents = self.split_text(text, doc_id, filename)
        return documents