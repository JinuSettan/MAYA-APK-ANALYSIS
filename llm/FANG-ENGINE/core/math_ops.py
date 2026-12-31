def matmul(a, b):
    if not a or not b:
        raise ValueError("Matrices cannot be empty")

    if any(len(row) != len(a[0]) for row in a):
        raise ValueError("Matrix A has inconsistent rows")

    if any(len(row) != len(b[0]) for row in b):
        raise ValueError("Matrix B has inconsistent rows")

    if len(a[0]) != len(b):
        raise ValueError("Matrix dimensions do not match")

    rows = len(a)
    inner = len(b)
    cols = len(b[0])

    result = []

    for i in range(rows):
        row = []

        for j in range(cols):
            total = 0.0

            for k in range(inner):
                total += a[i][k] * b[k][j]

            row.append(total)

        result.append(row)

    return result
