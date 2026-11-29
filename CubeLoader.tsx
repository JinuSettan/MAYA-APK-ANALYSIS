import { useEffect, useState } from 'react';
import { View } from 'react-native';
import Svg, { Polygon } from 'react-native-svg';

type V = [number, number, number];
// Each face: normal, two in-plane axes, sticker colour
const FACES: { n: V; u: V; v: V; c: string }[] = [
  { n: [0, 0, 1], u: [1, 0, 0], v: [0, 1, 0], c: '#e53935' },
  { n: [0, 0, -1], u: [-1, 0, 0], v: [0, 1, 0], c: '#fb8c00' },
  { n: [1, 0, 0], u: [0, 0, -1], v: [0, 1, 0], c: '#fdd835' },
  { n: [-1, 0, 0], u: [0, 0, 1], v: [0, 1, 0], c: '#f5f5f5' },
  { n: [0, 1, 0], u: [1, 0, 0], v: [0, 0, -1], c: '#1e88e5' },
  { n: [0, -1, 0], u: [1, 0, 0], v: [0, 0, 1], c: '#43a047' },
];

export default function CubeLoader({ size = 28 }: { size?: number }) {
  const [t, setT] = useState(0);

  useEffect(() => {
    let id: number;
    let start: number | null = null;
    const tick = (now: number) => {
      if (start === null) start = now;
      setT((now - start) / 1000);
      id = requestAnimationFrame(tick);
    };
    id = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(id);
  }, []);

  const ay = t * 2.4;
  const ax = 0.55 + Math.sin(t * 1.3) * 0.35;

  const rotate = ([x, y, z]: V): V => {
    const x1 = x * Math.cos(ay) + z * Math.sin(ay);
    const z1 = -x * Math.sin(ay) + z * Math.cos(ay);
    return [x1, y * Math.cos(ax) - z1 * Math.sin(ax), y * Math.sin(ax) + z1 * Math.cos(ax)];
  };

  // Cube spans -1..1; 0.28 keeps the corners inside the box while rotating
  const k = size * 0.28;
  const quad = (f: (typeof FACES)[number], u0: number, u1: number, v0: number, v1: number) =>
    [[u0, v0], [u1, v0], [u1, v1], [u0, v1]]
      .map(([a, b]) => {
        const p = rotate([0, 1, 2].map((i) => f.n[i] + f.u[i] * a + f.v[i] * b) as V);
        return `${size / 2 + p[0] * k},${size / 2 - p[1] * k}`;
      })
      .join(' ');

  return (
    <View style={{ width: size, height: size }} accessibilityLabel="Loading">
      <Svg width={size} height={size}>
        {FACES.filter((f) => rotate(f.n)[2] > 0).flatMap((f) => [
          <Polygon key={f.c} points={quad(f, -1, 1, -1, 1)} fill="#111" />,
          ...[0, 1, 2].flatMap((r) =>
            [0, 1, 2].map((c) => {
              const u = -1 + (c * 2) / 3;
              const v = -1 + (r * 2) / 3;
              return (
                <Polygon
                  key={`${f.c}${r}${c}`}
                  points={quad(f, u + 0.07, u + 0.6, v + 0.07, v + 0.6)}
                  fill={f.c}
                />
              );
            }),
          ),
        ])}
      </Svg>
    </View>
  );
}
