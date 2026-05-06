"""
打包脚本：将项目打包为 zip 文件，排除不需要的文件和目录。
"""
import os
import zipfile
from pathlib import Path

# 项目根目录
PROJECT_DIR = Path(__file__).parent.resolve()
PROJECT_NAME = PROJECT_DIR.name  # 仓储管理系统628

# 输出目录和文件
OUTPUT_DIR = PROJECT_DIR.parent / "交付产物"
OUTPUT_ZIP = OUTPUT_DIR / f"{PROJECT_NAME}.zip"

# 需要排除的目录名（匹配任意层级）
EXCLUDE_DIRS = {
    "node_modules",
    "venv",
    ".venv",
    "__pycache__",
    ".git",
    ".svn",
    ".hg",
    ".idea",
    ".vscode",
    ".windsurf",
    ".omc",
    ".agent",
    ".playwright-mcp",
    "docs",
    "target",
    "dist",
    ".gradle",
    ".mvn",
    ".cache",
    ".tmp",
    ".DS_Store",
    "Thumbs.db",
}

# 需要排除的文件名（精确匹配）
EXCLUDE_FILES = {
    "result.md",
    "Rule.md",
    "CLAUDE.md",
    "项目轨迹.md",
    "轨迹.md",
    "nul",
    "pack.py",  # 排除打包脚本自身
    ".gitignore",
    ".gitattributes",
    ".dockerignore",
    ".editorconfig",
    ".env",
    ".env.local",
    ".env.development",
    ".env.production",
}

# 需要排除的文件扩展名
EXCLUDE_EXTENSIONS = {
    ".log",
    ".tmp",
    ".bak",
    ".swp",
    ".swo",
    ".pyc",
    ".pyo",
    ".class",
    ".jar",
    ".war",
}


def should_exclude(path: Path, rel_path: Path) -> bool:
    """判断文件或目录是否应该被排除"""
    name = path.name

    # 排除目录
    if path.is_dir():
        if name in EXCLUDE_DIRS:
            return True
        # 排除隐藏目录（以.开头，但保留必要的）
        if name.startswith(".") and name not in {"."}:
            return True
        return False

    # 排除文件
    if name in EXCLUDE_FILES:
        return True

    # 排除特定扩展名
    if path.suffix.lower() in EXCLUDE_EXTENSIONS:
        return True

    return False


def collect_files(project_dir: Path):
    """收集需要打包的文件列表"""
    files = []
    for root, dirs, filenames in os.walk(project_dir):
        root_path = Path(root)
        rel_root = root_path.relative_to(project_dir)

        # 过滤目录（原地修改 dirs 以阻止 os.walk 进入）
        dirs[:] = [
            d for d in dirs
            if not should_exclude(root_path / d, rel_root / d)
        ]

        for filename in filenames:
            file_path = root_path / filename
            rel_file = rel_root / filename
            if not should_exclude(file_path, rel_file):
                files.append((file_path, rel_file))

    return files


def main():
    print(f"项目目录: {PROJECT_DIR}")
    print(f"输出文件: {OUTPUT_ZIP}")
    print()

    # 创建输出目录
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    # 收集文件
    files = collect_files(PROJECT_DIR)

    # 打包
    with zipfile.ZipFile(OUTPUT_ZIP, "w", zipfile.ZIP_DEFLATED) as zf:
        for file_path, rel_path in sorted(files, key=lambda x: x[1]):
            archive_name = f"{PROJECT_NAME}/{rel_path.as_posix()}"
            zf.write(file_path, archive_name)
            print(f"  添加: {rel_path}")

    # 统计
    zip_size = OUTPUT_ZIP.stat().st_size
    if zip_size > 1024 * 1024:
        size_str = f"{zip_size / 1024 / 1024:.2f} MB"
    else:
        size_str = f"{zip_size / 1024:.2f} KB"

    print()
    print(f"打包完成！共 {len(files)} 个文件")
    print(f"输出文件: {OUTPUT_ZIP}")
    print(f"文件大小: {size_str}")


if __name__ == "__main__":
    main()
