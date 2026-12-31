from core.linear import linear
from core.rope import apply_rope
from core.attention import scaled_dot_product_attention


def multi_head_attention(
    sequence,
    q_weights,
    k_weights,
    v_weights,
    o_weights,
    num_heads,
):
    if not sequence:
        raise ValueError("Sequence cannot be empty")

    hidden = len(sequence[0])

    if num_heads <= 0 or hidden == 0 or hidden % num_heads != 0:
        raise ValueError("Invalid head dimensions")

    head_dim = hidden // num_heads

    if head_dim % 2 != 0:
        raise ValueError("Head dimension must be even for RoPE")

    if any(len(token) != hidden for token in sequence):
        raise ValueError("Sequence dimension mismatch")

    # Compute projections once.
    q_all = [linear(token, q_weights) for token in sequence]
    k_all = [linear(token, k_weights) for token in sequence]
    v_all = [linear(token, v_weights) for token in sequence]

    outputs = []

    for position in range(len(sequence)):
        combined = []

        for head in range(num_heads):
            start = head * head_dim
            end = start + head_dim

            # Apply RoPE independently within each head.
            query_head = apply_rope(
                q_all[position][start:end], position
            )

            key_heads = [
                apply_rope(key[start:end], pos)
                for pos, key in enumerate(k_all[:position + 1])
            ]

            value_heads = [
                value[start:end]
                for value in v_all[:position + 1]
            ]

            head_output, _ = scaled_dot_product_attention(
                query_head, key_heads, value_heads
            )

            combined.extend(head_output)

        outputs.append(linear(combined, o_weights))

    return outputs
