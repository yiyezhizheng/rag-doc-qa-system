from fastapi import APIRouter, Depends, HTTPException
from fastapi.responses import StreamingResponse
import logging
import json

from app.models.chat import ChatRequest, ChatResponse, SourceDocument
from app.core.dependencies import get_vector_store, get_llm_generator
from app.services.vector_store import VectorStore
from app.services.llm_generator import LLMGenerator

router = APIRouter()
logger = logging.getLogger(__name__)

@router.post("/chat", response_model=ChatResponse, summary="智能问答")
async def chat(
    request: ChatRequest,
    vector_store: VectorStore = Depends(get_vector_store),
    llm_generator: LLMGenerator = Depends(get_llm_generator)
):
    """
    智能问答：检索相关文档→生成答案
    """
    try:
        logger.info(f"收到问答请求: doc_id={request.doc_id}, question={request.question}")
        
        # 1. 检索相关文档片段
        sources = vector_store.search(
            query=request.question,
            doc_id=request.doc_id
        )
        
        logger.info(f"检索到{len(sources)}个相关文档片段")
        
        # 2. 生成答案
        answer = llm_generator.generate_answer(
            question=request.question,
            sources=sources
        )
        
        # 3. 转换来源格式
        source_docs = [
            SourceDocument(
                content=source["content"],
                score=source["score"]
            ) for source in sources
        ]
        
        return ChatResponse(
            answer=answer,
            sources=source_docs,
            success=True
        )
    
    except Exception as e:
        logger.error(f"问答失败: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"问答失败: {str(e)}")

@router.post("/chat/stream", summary="智能问答（流式输出）")
async def chat_stream(
    request: ChatRequest,
    vector_store: VectorStore = Depends(get_vector_store),
    llm_generator: LLMGenerator = Depends(get_llm_generator)
):
    """
    智能问答（流式输出）：检索相关文档→流式生成答案
    """
    try:
        logger.info(f"收到流式问答请求: doc_id={request.doc_id}, question={request.question}")
        
        # 1. 检索相关文档片段
        sources = vector_store.search(
            query=request.question,
            doc_id=request.doc_id
        )
        
        logger.info(f"检索到{len(sources)}个相关文档片段")
        
        # 2. 流式生成答案
        async def generate():
            # 首先发送sources信息
            source_docs = [
                {
                    "content": source["content"],
                    "score": source["score"]
                } for source in sources
            ]
            yield f"data: {json.dumps({'type': 'sources', 'sources': source_docs})}\n\n"
            
            # 然后发送答案内容
            for chunk in llm_generator.generate_answer_stream(
                question=request.question,
                sources=sources
            ):
                yield f"data: {json.dumps({'type': 'content', 'content': chunk})}\n\n"
        
        return StreamingResponse(generate(), media_type="text/event-stream")
    
    except Exception as e:
        logger.error(f"流式问答失败: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"流式问答失败: {str(e)}")