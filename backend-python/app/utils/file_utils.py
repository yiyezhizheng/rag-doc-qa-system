import os

def get_file_extension(file_path: str) -> str:
    """获取文件扩展名"""
    return os.path.splitext(file_path)[1]

def get_file_size(file_path: str) -> int:
    """获取文件大小（字节）"""
    return os.path.getsize(file_path)

def file_exists(file_path: str) -> bool:
    """检查文件是否存在"""
    return os.path.exists(file_path) and os.path.isfile(file_path)

def delete_file(file_path: str) -> bool:
    """删除文件"""
    try:
        if file_exists(file_path):
            os.remove(file_path)
            return True
        return False
    except Exception:
        return False