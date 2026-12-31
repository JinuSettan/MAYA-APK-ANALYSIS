import math
from core.causal_mask import causal_mask


def main():
    mask = causal_mask(4)

    print("\nFANG CAUSAL MASK TEST")
    print("-" * 35)

    for row in mask:
        print(row)

    print("-" * 35)

    assert len(mask) == 4

    for i in range(4):
        for j in range(4):
            if j <= i:
                assert mask[i][j] == 0.0
            else:
                assert mask[i][j] == float("-inf")

    print("TEST: PASS")


if __name__ == "__main__":
    main()
