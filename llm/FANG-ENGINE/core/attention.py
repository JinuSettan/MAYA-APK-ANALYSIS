import math


def scaled_dot_product_attention(query, keys, values):
    if not query:
        raise ValueError("Query cannot be empty")

    if not keys or not values:
        raise ValueError("Keys and values cannot be empty")

    if len(keys) != len(values):
        raise ValueError("Keys and values length mismatch")

    dim = len(query)

    if dim == 0:
        raise ValueError("Query dimension cannot be zero")

    if any(len(k) != dim for k in keys):
        raise ValueError("Key dimension mismatch")

    if any(len(v) == 0 for v in values):
        raise ValueError("Value cannot be empty")

    scores = []

    for key in keys:
        score = sum(
            q * k for q, k in zip(query, key)
        ) / math.sqrt(dim)
        scores.append(score)

    maximum = max(scores)
    exp_scores = [
        math.exp(score - maximum)
        for score in scores
    ]

    total = sum(exp_scores)
    weights = [x / total for x in exp_scores]

    output_dim = len(values[0])

    if any(len(v) != output_dim for v in values):
        raise ValueError("Value dimension mismatch")

    output = []

    for j in range(output_dim):
        result = sum(
            weights[i] * values[i][j]
            for i in range(len(values))
        )
        output.append(result)

    return output, weights
