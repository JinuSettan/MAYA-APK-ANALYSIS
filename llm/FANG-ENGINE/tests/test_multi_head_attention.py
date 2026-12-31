from core.multi_head_attention import multi_head_attention


def main():
    sequence = [
        [1.0, 0.0, 0.0, 1.0],
        [0.0, 1.0, 1.0, 0.0],
    ]

    identity = [
        [1.0, 0.0, 0.0, 0.0],
        [0.0, 1.0, 0.0, 0.0],
        [0.0, 0.0, 1.0, 0.0],
        [0.0, 0.0, 0.0, 1.0],
    ]

    result = multi_head_attention(
        sequence,
        identity,
        identity,
        identity,
        identity,
        num_heads=2,
    )

    print("\nFANG MULTI-HEAD ATTENTION TEST")
    print("-" * 40)
    print("Input:", sequence)
    print("Output:", result)
    print("-" * 40)

    assert len(result) == 2
    assert all(len(token) == 4 for token in result)
    assert all(
        all(isinstance(x, float) for x in token)
        for token in result
    )

    assert result[0] == sequence[0]

    print("TEST: PASS")


if __name__ == "__main__":
    main()
