from typing import List, Iterator
from langchain_core.language_models import BaseChatModel
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

from app.core.config import get_settings

settings = get_settings()

# 提示词模板（明确指令，引导LLM生成完整答案）
PROMPT_TEMPLATE = """
你是一个专业的法律文档问答助手。请根据提供的上下文信息，详细回答用户的问题。

## 规则：
1. 仔细阅读上下文，找到与问题相关的内容
2. 从上下文中提取答案，用自然、流畅的语言整理回答
3. 如果上下文包含多个相关条款，请全部列出
4. 如果上下文中没有相关信息，直接回答"未找到相关信息"

## 示例：
上下文：
[1] 第七条 有下列情形之一的，禁止结婚：
（一）直系血亲和三代以内的旁系血亲；
（二）患有医学上认为不应当结婚的疾病。

问题：什么情况禁止结婚？

回答：根据第七条规定，有下列情形之一的，禁止结婚：
（一）直系血亲和三代以内的旁系血亲；
（二）患有医学上认为不应当结婚的疾病。

---

上下文：
{context}

问题：{question}

回答：
"""

class LLMGenerator:
    def __init__(self, llm: BaseChatModel):
        self.llm = llm
        self.prompt = ChatPromptTemplate.from_template(PROMPT_TEMPLATE)
        self.chain = self.prompt | self.llm | StrOutputParser()

    def generate_answer(self, question: str, sources: List[dict]) -> str:
        """基于检索到的上下文生成答案"""
        if not sources:
            return "抱歉，我在文档中没有找到相关信息"
        
        # 拼接上下文（只取相似度最高的前3个）
        context = "\n\n".join([f"[{i+1}] {source['content']}" for i, source in enumerate(sources[:3])])
        
        # 调用LLM生成答案
        answer = self.chain.invoke({
            "context": context,
            "question": question
        })
        
        return answer.strip()
    
    def generate_answer_stream(self, question: str, sources: List[dict]) -> Iterator[str]:
        """基于检索到的上下文流式生成答案"""
        if not sources:
            yield "抱歉，我在文档中没有找到相关信息"
            return
        
        # 拼接上下文（只取相似度最高的前3个，减少上下文长度）
        context = "\n\n".join([f"[{i+1}] {source['content']}" for i, source in enumerate(sources[:3])])
        
        # 创建流式链
        stream_chain = self.prompt | self.llm
        
        try:
            # 流式输出
            for chunk in stream_chain.stream({
                "context": context,
                "question": question
            }):
                yield chunk.content
        except Exception as e:
            yield f"抱歉，生成答案时出现错误: {str(e)}"