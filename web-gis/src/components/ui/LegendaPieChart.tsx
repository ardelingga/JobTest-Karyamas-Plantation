"use client";

import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer } from "recharts";
import { getLegendaColor } from "@/lib/legenda-colors";
import type { LegendaItem } from "@/lib/regions-api";

interface Props {
  items: LegendaItem[];
  loading: boolean;
}

interface TooltipPayload {
  name: string;
  value: number;
}

function CustomTooltip({ active, payload }: { active?: boolean; payload?: { name: string; value: number; payload: TooltipPayload }[] }) {
  if (!active || !payload?.length) return null;
  const { name, value } = payload[0];
  const total = payload[0].payload;
  void total;
  return (
    <div
      className="text-xs px-2.5 py-1.5 rounded shadow-lg"
      style={{ backgroundColor: "#0d1b2e", border: "1px solid rgba(255,255,255,0.12)", color: "rgba(255,255,255,0.9)" }}
    >
      <p className="font-medium truncate max-w-[160px]">{name}</p>
      <p style={{ color: "rgba(147,197,253,0.7)" }}>{value.toLocaleString()} titik</p>
    </div>
  );
}

export function LegendaPieChart({ items, loading }: Props) {
  const total = items.reduce((s, i) => s + i.count, 0);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-[160px]">
        <p className="text-xs" style={{ color: "rgba(255,255,255,0.3)" }}>Memuat…</p>
      </div>
    );
  }

  if (!items.length) {
    return (
      <div className="flex items-center justify-center h-[160px]">
        <p className="text-xs" style={{ color: "rgba(255,255,255,0.3)" }}>Tidak ada data</p>
      </div>
    );
  }

  return (
    <div>
      {/* Donut chart */}
      <div className="relative" style={{ height: 160 }}>
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={items}
              dataKey="count"
              nameKey="name"
              cx="50%"
              cy="50%"
              innerRadius={48}
              outerRadius={68}
              paddingAngle={1}
              strokeWidth={0}
            >
              {items.map((item) => (
                <Cell key={item.name} fill={getLegendaColor(item.name)} />
              ))}
            </Pie>
            <Tooltip content={<CustomTooltip />} />
          </PieChart>
        </ResponsiveContainer>

        {/* Center label */}
        <div
          className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none"
          style={{ top: 0 }}
        >
          <span className="text-base font-bold" style={{ color: "rgba(255,255,255,0.9)" }}>
            {total.toLocaleString()}
          </span>
          <span className="text-xs" style={{ color: "rgba(147,197,253,0.55)" }}>
            titik
          </span>
        </div>
      </div>

      {/* Legend list */}
      <div className="mt-1 space-y-1 max-h-36 overflow-y-auto pr-1">
        {items.map((item) => {
          const pct = total > 0 ? ((item.count / total) * 100).toFixed(1) : "0.0";
          const color = getLegendaColor(item.name);
          return (
            <div key={item.name} className="flex items-center gap-1.5">
              <span
                className="w-2 h-2 rounded-full flex-shrink-0"
                style={{ backgroundColor: color }}
              />
              <span
                className="text-xs flex-1 truncate"
                style={{ color: "rgba(255,255,255,0.7)" }}
                title={item.name}
              >
                {item.name}
              </span>
              <span className="text-xs flex-shrink-0 tabular-nums" style={{ color: "rgba(147,197,253,0.6)" }}>
                {pct}%
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}
