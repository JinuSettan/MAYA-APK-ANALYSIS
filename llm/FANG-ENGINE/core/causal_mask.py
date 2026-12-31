def causal_mask(sequence_length):
    if sequence_length <= 0:
        raise ValueError("Sequence length must be positive")

    mask = []

    for i in range(sequence_length):
        row = []

        for j in range(sequence_length):
            row.append(0.0 if j <= i else float("-inf"))

        mask.append(row)

    return mask
