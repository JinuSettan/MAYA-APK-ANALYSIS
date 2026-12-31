import math
from core.attention import scaled_dot_product_attention


def main():
    query = [1.0, 0.0]

    keys = [
        [1.0, 0.0],
        [0.0, 1.0],
    ]

    values = [
        [10.0, 0.0],
        [0.0, 10.0],
    ]

    output, weights = scaled_dot_product_attention(
        query, keys, values
    )

    print("\nFANG ATTENTION TEST")
    print("-" * 35)
    print("Output:", output)
    print("Weights:", weights)
    print("Weight sum:", sum(weights))
    print("-" * 35)

    assert len(output) == 2
    assert len(weights) == 2
    assert abs(sum(weights) - 1.0) < 1e-9
    assert weights[0] > weights[1]
    assert output[0] > output[1]

    print("TEST: PASS")


if __name__ == "__main__":
    main()
