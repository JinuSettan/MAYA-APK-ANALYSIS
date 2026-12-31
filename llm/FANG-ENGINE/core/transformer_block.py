from core.rms_norm import rms_norm
from core.linear import linear
from core.activations import silu
from core.multi_head_attention import multi_head_attention


def transformer_block(sequence, norm1_weights, norm2_weights, q_weights, k_weights, v_weights, o_weights, gate_weights, up_weights, down_weights, num_heads):
    if not sequence:
        raise ValueError("Sequence cannot be empty")

    hidden = len(sequence[0])

    if any(len(token) != hidden for token in sequence):
        raise ValueError("Sequence dimension mismatch")

    if len(norm1_weights) != hidden or len(norm2_weights) != hidden:
        raise ValueError("Normalization dimension mismatch")

    normalized = [rms_norm(token, norm1_weights) for token in sequence]

    attention_output = multi_head_attention(
        normalized, q_weights, k_weights, v_weights, o_weights, num_heads
    )

    residual1 = [
        [x + y for x, y in zip(token, attention)]
        for token, attention in zip(sequence, attention_output)
    ]

    normalized2 = [rms_norm(token, norm2_weights) for token in residual1]

    mlp_output = []

    for token in normalized2:
        gate = linear(token, gate_weights)
        up = linear(token, up_weights)

        activated = [silu(g) * u for g, u in zip(gate, up)]

        mlp_output.append(linear(activated, down_weights))

    return [
        [x + y for x, y in zip(token, mlp)]
        for token, mlp in zip(residual1, mlp_output)
    ]
