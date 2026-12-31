from core.transformer_block import transformer_block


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

    weights = [1.0, 1.0, 1.0, 1.0]

    result = transformer_block(
        sequence,
        weights,
        weights,
        identity,
        identity,
        identity,
        identity,
        identity,
        identity,
        identity,
        num_heads=2,
    )

    print("\nFANG TRANSFORMER BLOCK TEST")
    print("-" * 40)
    print("Output:", result)
    print("-" * 40)

    assert len(result) == 2
    assert all(len(token) == 4 for token in result)
    assert all(
        all(isinstance(x, float) for x in token)
        for token in result
    )
    assert all(
        all(abs(x) < 1e6 for x in token)
        for token in result
    )

    print("TEST: PASS")


if __name__ == "__main__":
    main()
