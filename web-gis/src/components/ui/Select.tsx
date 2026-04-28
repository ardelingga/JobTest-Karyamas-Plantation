import React from "react";

interface SelectProps extends React.SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  error?: string;
  options: { value: string; label: string }[];
  placeholder?: string;
  icon?: React.ReactNode;
}

export function Select({ label, error, options, placeholder, icon, className = "", ...props }: SelectProps) {
  return (
    <div className="w-full">
      {label && (
        <label className="block text-[9px] font-semibold text-[#0d1b2e] uppercase tracking-[0.2em] mb-0.5 ml-1">
          {label}
        </label>
      )}
      <div className="relative group">
        {icon && (
          <div className="absolute inset-y-0 left-3 flex items-center pointer-events-none text-gray-400 group-hover:text-amber-500 transition-colors z-10">
            {icon}
          </div>
        )}
        <select
          className={`
            w-full pr-10 py-1.5 text-xs bg-gray-50/50 border border-gray-200 rounded-lg
            appearance-none cursor-pointer
            focus:outline-none focus:ring-2 focus:ring-amber-400/50 focus:border-amber-400
            transition-all duration-300 ease-in-out
            hover:bg-white hover:shadow-sm
            ${icon ? "pl-10" : "pl-4"}
            ${error ? "border-red-500 focus:ring-red-500" : ""}
            ${className}
          `}
          {...props}
        >
          {placeholder && (
            <option value="" disabled>
              {placeholder}
            </option>
          )}
          {options.map((opt) => (
            <option key={opt.value} value={opt.value}>
              {opt.label}
            </option>
          ))}
        </select>

        {/* Custom Arrow Icon */}
        <div className="absolute inset-y-0 right-3 flex items-center pointer-events-none text-gray-400 group-hover:text-amber-500 transition-colors">
          <svg className="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
          </svg>
        </div>
      </div>
      {error && (
        <p className="text-xs text-red-500 mt-1 pl-1">{error}</p>
      )}
    </div>
  );
}
