from pydantic import BaseModel, Field
from typing import List, Optional

class SourceDocument(BaseModel):
    content: str = Field(..., description="引用的文本片段")
    score: float = Field(..., description="相似度得分")

class ChatRequest(BaseModel):
    doc_id: int = Field(..., description="文档ID")
    question: str = Field(..., description="用户问题")
    history: Optional[List[dict]] = Field([], description="对话历史")

class ChatResponse(BaseModel):
    success: bool = Field(True, description="是否成功")
    message: str = Field("", description="错误信息")
    chunkCount: int = Field(0, description="文本块数量")
    answer: str = Field(..., description="AI生成的答案")
    sources: List[SourceDocument] = Field([], description="引用的文档片段")