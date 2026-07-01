import os
import logging
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager

from app.core.config import get_settings
from app.core.dependencies import init_services, shutdown_services
from app.api.v1 import document, chat

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    handlers=[logging.StreamHandler()]
)

settings = get_settings()

# 创建临时目录
os.makedirs(settings.TEMP_DIR, exist_ok=True)
os.makedirs(settings.CHROMA_PERSIST_DIRECTORY, exist_ok=True)

@asynccontextmanager
async def lifespan(app: FastAPI):
    # 应用启动时初始化服务
    init_services()
    yield
    # 应用关闭时清理资源
    shutdown_services()

app = FastAPI(
    title="RAG智能文档问答AI服务",
    description="基于RAG技术的智能文档问答系统后端AI服务",
    version="1.0.0",
    lifespan=lifespan
)

# CORS配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # 开发环境允许所有来源
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(document.router, prefix="/api/ai/v1", tags=["文档处理"])
app.include_router(chat.router, prefix="/api/ai/v1", tags=["智能问答"])

@app.get("/health", tags=["健康检查"])
async def health_check():
    return {"status": "healthy", "service": "rag-ai-service"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(
        "app.main:app",
        host=settings.HOST,
        port=settings.PORT,
        reload=settings.DEBUG
    )