"use client";

import { useState } from "react";
import { Sidebar } from "./Sidebar";
import { Header } from "./Header";
import { ClientMap } from "@/components/map/ClientMap";

export function AppShell() {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  return (
    <main className="flex h-screen w-screen overflow-hidden">
      {/* Mobile/tablet backdrop */}
      {sidebarOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-[1050] lg:hidden"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />

      <div className="flex flex-col flex-1 overflow-hidden min-w-0">
        <Header onMenuClick={() => setSidebarOpen(true)} />
        <div className="flex-1 relative overflow-hidden">
          <ClientMap />
        </div>
      </div>
    </main>
  );
}
