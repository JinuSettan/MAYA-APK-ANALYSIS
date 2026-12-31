def linear(values, weights, bias=None):
    if not values:
        raise ValueError("Input cannot be empty")

    if not weights:
        raise ValueError("Weights cannot be empty")

    if any(len(row) != len(values) for row in weights):
        raise ValueError("Weight dimensions do not match input")

    if bias is not None and len(bias) != len(weights):
        raise ValueError("Bias dimensions mismatch")

    output = []

    for i, row in enumerate(weights):
        result = sum(
            x * w for x, w in zip(values, row)
        )

        if bias is not None:
            result += bias[i]

        output.append(result)

    return output
