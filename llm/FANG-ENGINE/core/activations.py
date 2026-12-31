import math


def silu(x):
    return x / (1.0 + math.exp(-x))


def softmax(values):
    if not values:
        raise ValueError("Softmax input cannot be empty")

    if not all(math.isfinite(x) for x in values):
        raise ValueError("Non-finite input")

    maximum = max(values)
    exps = [math.exp(x - maximum) for x in values]
    total = sum(exps)

    return [x / total for x in exps]
