import math


def apply_rope(values, position, theta=10000.0):
    if not values:
        raise ValueError("Input cannot be empty")

    if len(values) % 2 != 0:
        raise ValueError("RoPE requires an even dimension")

    if position < 0:
        raise ValueError("Position cannot be negative")

    result = []

    for i in range(0, len(values), 2):
        x1 = values[i]
        x2 = values[i + 1]

        frequency = 1.0 / (
            theta ** (i / len(values))
        )

        angle = position * frequency

        cos_value = math.cos(angle)
        sin_value = math.sin(angle)

        result.append(x1 * cos_value - x2 * sin_value)
        result.append(x1 * sin_value + x2 * cos_value)

    return result
