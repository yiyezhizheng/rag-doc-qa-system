from fastapi import APIRouter, Depends, HTTPException
import logging

from app.models.document import DocumentProcessRequest, DocumentProcessResponse
from app.core.dependencies import get_vector_store
from app.services.document_processor import DocumentProcessor
from app.services.vector_store import VectorStore

router = APIRouter()
logger = logging.getLogger(__name__)

document_processor = DocumentProcessor()

@router.post("/process", response_model=DocumentProcessResponse, summary="处理文档")
async def process_document(
    request: DocumentProcessRequest,
    vector_store: VectorStore = Depends(get_vector_store)
):
    """
    处理文档：加载→解析→分块→向量化→存储
    """
    try:
        print("========== 收到文档处理请求 ==========")
        print(f"doc_id: {request.doc_id}")
        print(f"file_path: {request.file_path}")
        print(f"filename: {request.filename}")
        
        # 1. 处理文档
        documents = document_processor.process(
            file_path=request.file_path,
            doc_id=request.doc_id,
            filename=request.filename
        )
        
        if not documents:
            raise HTTPException(status_code=400, detail="文档内容为空或无法提取文本")
        
        # 2. 先删除该文档已有的向量（防止重复处理）
        deleted_count = vector_store.delete_by_doc_id(request.doc_id)
        if deleted_count > 0:
            logger.info(f"删除文档{request.doc_id}的旧向量: {deleted_count}条")
        
        # 3. 添加新向量
        added_count = vector_store.add_documents(documents)
        
        print(f"文档处理完成: doc_id={request.doc_id}, 生成{added_count}个文本块")
        
        response = DocumentProcessResponse(
            success=True,
            chunk_count=added_count,
            message=f"文档处理成功，生成{added_count}个文本块"
        )
        print(f"返回响应: {response.model_dump_json()}")
        
        return response
    
    except FileNotFoundError as e:
        logger.error(f"文档不存在: {e}")
        raise HTTPException(status_code=404, detail=str(e))
    except ValueError as e:
        logger.error(f"不支持的文件格式: {e}")
        raise HTTPException(status_code=400, detail=str(e))
    except Exception as e:
        logger.error(f"文档处理失败: {e}", exc_info=True)
        raise HTTPException(status_code=500, detail=f"文档处理失败: {str(e)}")