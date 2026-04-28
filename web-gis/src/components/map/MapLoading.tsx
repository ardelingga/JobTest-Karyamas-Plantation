"use client";

export function MapLoading() {
  return (
    <div className="absolute inset-0 flex flex-col items-center justify-center bg-gray-50 z-[9999]">
      <div className="relative">
        {/* Modern clean spinner */}
        <div className="w-16 h-16 border-4 border-amber-500/20 border-t-amber-500 rounded-full animate-spin" />
        
        {/* Subtle pulsing background behind the spinner */}
        <div className="absolute inset-0 w-16 h-16 bg-amber-500/10 rounded-full animate-ping scale-150 opacity-20" />
      </div>
      
      <div className="mt-6 flex flex-col items-center gap-2">
        <p className="text-gray-900 font-bold text-sm uppercase tracking-widest">
          Loading <span className="text-amber-600">Map Data</span>
        </p>
        <div className="flex gap-1.5">
          <div className="w-1.5 h-1.5 bg-amber-500 rounded-full animate-bounce [animation-delay:-0.3s]" />
          <div className="w-1.5 h-1.5 bg-amber-500 rounded-full animate-bounce [animation-delay:-0.15s]" />
          <div className="w-1.5 h-1.5 bg-amber-500 rounded-full animate-bounce" />
        </div>
      </div>
    </div>
  );
}
