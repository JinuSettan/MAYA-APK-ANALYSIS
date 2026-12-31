import struct
import tempfile
from pathlib import Path

from core.gguf_reader import GGUFReader


def write_string(file, text):
    data = text.encode("utf-8")
    file.write(struct.pack("<Q", len(data)))
    file.write(data)


def create_test_file(path):
    with open(path, "wb") as f:
        f.write(b"GGUF")
        f.write(struct.pack("<I", 3))
        f.write(struct.pack("<Q", 1))
        f.write(struct.pack("<Q", 1))

        # Metadata
        write_string(f, "general.architecture")
        f.write(struct.pack("<I", 8))
        write_string(f, "llama")

        # Tensor descriptor
        write_string(f, "test.weight")
        f.write(struct.pack("<I", 2))
        f.write(struct.pack("<Q", 2))
        f.write(struct.pack("<Q", 2))
        f.write(struct.pack("<I", 0))
        f.write(struct.pack("<Q", 0))

        # Align tensor data to 32 bytes
        while f.tell() % 32:
            f.write(b"\x00")

        # Actual F32 tensor values
        f.write(struct.pack("<4f", 1.5, -2.0, 3.25, 4.5))


def main():
    with tempfile.TemporaryDirectory() as folder:
        path = Path(folder) / "test.gguf"
        create_test_file(path)

        reader = GGUFReader(path)
        info = reader.inspect()
        tensor = info["tensors"][0]

        values = reader.read_f32_tensor(info, tensor)

        print("\nFANG-ENGINE F32 DATA TEST")
        print("-" * 40)
        print("Tensor:", tensor["name"])
        print("Dimensions:", tensor["dimensions"])
        print("Data offset:", info["data_start"])
        print("Values:", values)
        print("-" * 40)

        assert values == (1.5, -2.0, 3.25, 4.5)

        print("TEST: PASS")


if __name__ == "__main__":
    main()
