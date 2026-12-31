from core.math_ops import matmul


def main():
    a = [
        [1, 2],
        [3, 4],
    ]

    b = [
        [5, 6],
        [7, 8],
    ]

    result = matmul(a, b)

    expected = [
        [19.0, 22.0],
        [43.0, 50.0],
    ]

    print("\nFANG MATRIX MULTIPLICATION TEST")
    print("-" * 35)
    print("Result:", result)
    print("-" * 35)

    assert result == expected

    print("TEST: PASS")


if __name__ == "__main__":
    main()
