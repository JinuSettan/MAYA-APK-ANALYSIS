from core.rms_norm import rms_norm


def main():
    values = [1.0, 2.0, 3.0, 4.0]
    weights = [1.0, 1.0, 1.0, 1.0]

    result = rms_norm(values, weights)

    print("\nFANG RMSNorm TEST")
    print("-" * 35)
    print("Input:", values)
    print("Output:", result)
    print("-" * 35)

    assert len(result) == 4
    assert all(abs(x) < 10 for x in result)
    assert all(x > 0 for x in result)

    print("TEST: PASS")


if __name__ == "__main__":
    main()
