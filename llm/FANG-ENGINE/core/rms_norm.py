import math


def rms_norm(values, weights, epsilon=1e-6):
    if len(values) != len(weights):
        raise ValueError("Dimension mismatch")

    if not values:
        raise ValueError("Input cannot be empty")

    if not all(math.isfinite(x) for x in values):
        raise ValueError("Non-finite input")

    mean_square = sum(x * x for x in values) / len(values)
    scale = 1.0 / math.sqrt(mean_square + epsilon)

    return [
        x * scale * w
        for x, w in zip(values, weights)
    ]
