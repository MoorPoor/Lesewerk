"""Extract candidate license/notice files from actual packaged archives for human review."""
import io
import pathlib
import sys
import zipfile
out = pathlib.Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)
for src in map(pathlib.Path, sys.argv[2:]):
    with zipfile.ZipFile(src) as z:
        def extract(archive, prefix):
            for i, item in enumerate(archive.infolist()):
                name = pathlib.PurePosixPath(item.filename).name
                if item.is_dir() or item.file_size > 8 * 1024 * 1024:
                    continue
                if not name.lower().endswith(('.class', '.so', '.dex', '.o', '.a', '.kotlin_metadata')) and any(k in name.lower() for k in ('license', 'licence', 'notice', 'copyright', 'copying')):
                    target = out / (prefix + '-' + str(i) + '-' + name)
                    target.write_bytes(archive.read(item))
                elif name.endswith('.jar'):
                    try:
                        with zipfile.ZipFile(io.BytesIO(archive.read(item))) as nested:
                            extract(nested, prefix + '-' + str(i))
                    except zipfile.BadZipFile:
                        pass
        extract(z, src.name)
