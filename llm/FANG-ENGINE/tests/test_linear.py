from core.linear import linear


def main():
    values = [2.0, 3.0]

    weights = [
        [1.0, 2.0],
        [3.0, 4.0],
    ]

    bias = [0.5, -0.5]

    result = linear(values, weights, bias)

    print("\nFANG LINEAR TEST")
    print("-" * 35)
    print("Output:", result)
    print("-" * 35)

    assert result == [8.5, 17.5]

    print("TEST: PASS")


if __name__ == "__main__":
    main()
