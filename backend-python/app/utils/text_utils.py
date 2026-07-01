import re

def clean_text(text: str) -> str:
    """清洗文本，去除多余空格和特殊字符"""
    # 替换多个换行符为单个换行符
    text = re.sub(r'\n+', '\n', text)
    # 替换多个空格为单个空格
    text = re.sub(r' +', ' ', text)
    # 替换多个制表符为单个空格
    text = re.sub(r'\t+', ' ', text)
    # 去除首尾空白
    text = text.strip()
    return text

def truncate_text(text: str, max_length: int = 200) -> str:
    """截断文本到指定长度"""
    if len(text) <= max_length:
        return text
    return text[:max_length] + "..."