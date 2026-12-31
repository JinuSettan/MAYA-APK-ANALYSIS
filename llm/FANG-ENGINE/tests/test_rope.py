import math
from core.rope import apply_rope


def main():
    values = [1.0, 0.0, 0.0, 1.0]

    result_0 = apply_rope(values, position=0)
    result_1 = apply_rope(values, position=1)

    print("\nFANG RoPE TEST")
    print("-" * 35)
    print("Input:", values)
    print("Position 0:", result_0)
    print("Position 1:", result_1)
    print("-" * 35)

    assert len(result_0) == 4
    assert len(result_1) == 4

    # Position 0 should preserve the original vector.
    assert all(
        abs(a - b) < 1e-9
        for a, b in zip(values, result_0)
    )

    # Rotation preserves pairwise vector magnitude.
    for i in range(0, len(values), 2):
        before = values[i] ** 2 + values[i + 1] ** 2
        after = result_1[i] ** 2 + result_1[i + 1] ** 2
        assert abs(before - after) < 1e-9

    # Position 1 must rotate the vector.
    assert not all(
        abs(a - b) < 1e-9
        for a, b in zip(values, result_1)
    )

    print("TEST: PASS")


if __name__ == "__main__":
    main()
