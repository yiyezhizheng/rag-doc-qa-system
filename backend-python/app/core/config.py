from pydantic_settings import BaseSettings, SettingsConfigDict
from typing import List, Optional

class Settings(BaseSettings):
    model_config = SettingsConfigDict(
        env_file=".env", 
        env_file_encoding="utf-8",
        protected_namespaces=()
    )

    # FastAPI配置
    HOST: str = "0.0.0.0"
    PORT: int = 8000
    DEBUG: bool = True

    # 目录配置
    TEMP_DIR: str = "./temp"
    CHROMA_PERSIST_DIRECTORY: str = "./chroma_db"

    # 向量数据库配置
    CHROMA_COLLECTION_NAME: str = "document_embeddings"

    # 嵌入模型配置
    EMBEDDING_MODEL_NAME: str = "BAAI/bge-small-zh"
    EMBEDDING_DEVICE: str = "cpu"

    # LLM配置
    OLLAMA_BASE_URL: str = "http://localhost:11434"
    OLLAMA_MODEL_NAME: str = "qwen:7b"  # 使用已有的qwen:7b模型
    OLLAMA_TEMPERATURE: float = 0.1
    OLLAMA_TOP_P: float = 0.9

    # 文档处理配置
    CHUNK_SIZE: int = 500
    CHUNK_OVERLAP: int = 100
    CHUNK_SEPARATORS: List[str] = ["\n\n", "\n", "。", "！", "？", " ", ""]

    # 检索配置
    TOP_K: int = 5
    SCORE_THRESHOLD: float = 0.7

# 全局配置单例
_settings: Optional[Settings] = None

def get_settings() -> Settings:
    global _settings
    if _settings is None:
        _settings = Settings()
    return _settings