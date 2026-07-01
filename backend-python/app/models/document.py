from pydantic import BaseModel, Field
from typing import Optional

class DocumentProcessRequest(BaseModel):
    file_path: str = Field(..., description="Java后端保存的文档绝对路径")
    doc_id: int = Field(..., description="文档唯一ID（来自Java后端）")
    filename: Optional[str] = Field(None, description="文档名称")

class DocumentProcessResponse(BaseModel):
    success: bool = Field(True, description="是否处理成功")
    message: str = Field("", description="处理信息")
    chunk_count: int = Field(0, description="生成的文本块数量")
    answer: str = Field("", description="答案")
    sources: list = Field([], description="引用的文档片段")
    
    model_config = {"populate_by_name": True}