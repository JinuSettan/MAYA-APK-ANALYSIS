import math
from core.activations import silu, softmax


def main():
    values = [1.0, 2.0, 3.0]
    probs = softmax(values)

    print("\nFANG ACTIVATION TEST")
    print("-" * 35)
    print("SiLU(2):", silu(2.0))
    print("Softmax:", probs)
    print("Sum:", sum(probs))
    print("-" * 35)

    assert abs(silu(2.0) - 1.7615941559557646) < 1e-9
    assert abs(sum(probs) - 1.0) < 1e-9
    assert probs[2] > probs[1] > probs[0]

    print("TEST: PASS")


if __name__ == "__main__":
    main()
