from typing import Optional
from langchain_core.embeddings import Embeddings
from langchain_core.language_models import BaseChatModel

from app.core.config import get_settings
from app.services.vector_store import VectorStore
from app.services.llm_generator import LLMGenerator

settings = get_settings()

# 全局服务单例
_vector_store: Optional[VectorStore] = None
_llm_generator: Optional[LLMGenerator] = None
_embeddings: Optional[Embeddings] = None
_llm: Optional[BaseChatModel] = None

def init_services():
    """初始化所有服务（应用启动时调用）"""
    global _vector_store, _llm_generator, _embeddings, _llm
    
    # 初始化嵌入模型（使用配置文件中的模型）
    from langchain_community.embeddings import HuggingFaceBgeEmbeddings
    import os
    
    # 尝试使用本地缓存的模型路径
    local_model_path = os.path.expanduser(f"~/.cache/huggingface/hub/models--{settings.EMBEDDING_MODEL_NAME.replace('/', '--')}")
    
    # 如果本地存在模型，找到正确的快照目录
    model_name = settings.EMBEDDING_MODEL_NAME
    if os.path.exists(local_model_path):
        snapshots_dir = os.path.join(local_model_path, "snapshots")
        if os.path.exists(snapshots_dir):
            # 获取第一个快照目录
            snapshot_dirs = [d for d in os.listdir(snapshots_dir) if os.path.isdir(os.path.join(snapshots_dir, d))]
            if snapshot_dirs:
                model_name = os.path.join(snapshots_dir, snapshot_dirs[0])
                print(f"INFO: Using local model from: {model_name}")
    
    _embeddings = HuggingFaceBgeEmbeddings(
        model_name=model_name,
        model_kwargs={"device": settings.EMBEDDING_DEVICE},
        encode_kwargs={"normalize_embeddings": True},
    )
    
    # 初始化LLM
    from langchain_ollama import ChatOllama
    _llm = ChatOllama(
        base_url=settings.OLLAMA_BASE_URL,
        model=settings.OLLAMA_MODEL_NAME,
        temperature=settings.OLLAMA_TEMPERATURE,
        top_p=settings.OLLAMA_TOP_P
    )
    
    # 初始化向量存储
    _vector_store = VectorStore(_embeddings)
    
    # 初始化LLM生成器
    _llm_generator = LLMGenerator(_llm)

def shutdown_services():
    """关闭服务（应用退出时调用）"""
    global _vector_store, _llm_generator
    if _vector_store:
        _vector_store.close()
    _vector_store = None
    _llm_generator = None

def get_vector_store() -> VectorStore:
    """获取向量存储实例"""
    if _vector_store is None:
        raise RuntimeError("VectorStore not initialized")
    return _vector_store

def get_llm_generator() -> LLMGenerator:
    """获取LLM生成器实例"""
    if _llm_generator is None:
        raise RuntimeError("LLMGenerator not initialized")
    return _llm_generator