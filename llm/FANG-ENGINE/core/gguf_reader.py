import struct
import math


class GGUFReader:
    TYPES = {
        0: ("B", 1), 1: ("b", 1),
        2: ("H", 2), 3: ("h", 2),
        4: ("I", 4), 5: ("i", 4),
        6: ("f", 4), 7: ("?", 1),
        10: ("Q", 8), 11: ("q", 8),
        12: ("d", 8),
    }

    def __init__(self, path):
        self.path = path

    def read_exact(self, file, size):
        if size < 0 or size > 100_000_000:
            raise ValueError("Read size limit exceeded")

        data = file.read(size)
        if len(data) != size:
            raise EOFError("Unexpected end of GGUF file")
        return data

    def read_u32(self, file):
        return struct.unpack("<I", self.read_exact(file, 4))[0]

    def read_u64(self, file):
        return struct.unpack("<Q", self.read_exact(file, 8))[0]

    def read_string(self, file):
        length = self.read_u64(file)
        return self.read_exact(file, length).decode("utf-8")

    def read_value(self, file, value_type):
        if value_type == 8:
            return self.read_string(file)

        if value_type == 9:
            array_type = self.read_u32(file)
            count = self.read_u64(file)

            if count > 10_000_000:
                raise ValueError("Array size limit exceeded")

            return [
                self.read_value(file, array_type)
                for _ in range(count)
            ]

        if value_type not in self.TYPES:
            raise ValueError(f"Unsupported GGUF type: {value_type}")

        fmt, size = self.TYPES[value_type]
        return struct.unpack("<" + fmt, self.read_exact(file, size))[0]

    def inspect(self):
        with open(self.path, "rb") as file:
            if self.read_exact(file, 4) != b"GGUF":
                raise ValueError("Invalid GGUF magic")

            version = self.read_u32(file)
            tensor_count = self.read_u64(file)
            metadata_count = self.read_u64(file)

            if tensor_count > 1_000_000 or metadata_count > 1_000_000:
                raise ValueError("File count limit exceeded")

            metadata = {}

            for _ in range(metadata_count):
                key = self.read_string(file)
                value_type = self.read_u32(file)
                metadata[key] = self.read_value(file, value_type)

            tensors = []

            for _ in range(tensor_count):
                name = self.read_string(file)
                n_dims = self.read_u32(file)

                if n_dims > 8:
                    raise ValueError("Tensor dimension limit exceeded")

                dims = [self.read_u64(file) for _ in range(n_dims)]
                ggml_type = self.read_u32(file)
                offset = self.read_u64(file)

                tensors.append({
                    "name": name,
                    "dimensions": dims,
                    "ggml_type": ggml_type,
                    "offset": offset,
                })

            alignment = metadata.get("general.alignment", 32)

            if not isinstance(alignment, int) or alignment <= 0:
                raise ValueError("Invalid GGUF alignment")

            if alignment > 4096:
                raise ValueError("Alignment limit exceeded")

            position = file.tell()
            data_start = ((position + alignment - 1) // alignment) * alignment

            return {
                "version": version,
                "tensor_count": tensor_count,
                "metadata_count": metadata_count,
                "metadata": metadata,
                "tensors": tensors,
                "data_start": data_start,
                "file_size": file.seek(0, 2),
            }

    def read_f32_tensor(self, info, tensor):
        if tensor["ggml_type"] != 0:
            raise ValueError("Only F32 tensors supported currently")

        dims = tensor["dimensions"]

        if not dims or any(d <= 0 for d in dims):
            raise ValueError("Invalid tensor dimensions")

        count = math.prod(dims)

        if count > 10_000_000:
            raise ValueError("Tensor size limit exceeded")

        byte_size = count * 4
        start = info["data_start"] + tensor["offset"]
        end = start + byte_size

        if end > info["file_size"]:
            raise ValueError("Tensor data outside file bounds")

        with open(self.path, "rb") as file:
            file.seek(start)
            raw = self.read_exact(file, byte_size)

        values = struct.unpack("<" + "f" * count, raw)

        if not all(math.isfinite(v) for v in values):
            raise ValueError("Non-finite tensor value")

        return values
