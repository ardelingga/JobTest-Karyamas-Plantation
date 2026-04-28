import React from "react";
import Image from "next/image";

interface AuthLayoutProps {
  children: React.ReactNode;
  title: string;
  subtitle: string;
}

export function AuthLayout({ children, title, subtitle }: AuthLayoutProps) {
  return (
    <div className="flex min-h-screen w-full bg-white overflow-hidden">
      {/* Left side - Form */}
      <div className="flex flex-col w-full lg:w-[480px] p-8 sm:p-12 lg:p-16 relative">
        <div className="flex items-center gap-3 mb-10">
          <div className="w-10 h-10 rounded-lg bg-white flex items-center justify-center text-white font-bold text-sm">
            <Image src="/images/logo.png" alt="Logo" width={50} height={50} />
          </div>
          <div>
            <h1 className="text-gray-900 font-bold text-sm leading-tight uppercase tracking-wider">JobTest - Web GIS</h1>
            <p className="text-gray-900 font-semibold text-sm leading-tight uppercase tracking-wider">Karyamas Plantation</p>
          </div>
        </div>

        <div className="flex-1 flex flex-col justify-center">
          <div className="mb-8">
            <h2 className="text-3xl font-bold text-gray-900 mb-2">{title}</h2>
            <p className="text-gray-500">{subtitle}</p>
          </div>
          {children}
        </div>

        <div className="pt-8 mt-auto">
          <p className="text-xs text-gray-400">
            © {new Date().getFullYear()} JobTest Web GIS - Karyamas Plantation. All rights reserved.
          </p>
        </div>
      </div>

      {/* Right side - Image & Branding */}
      <div className="hidden lg:flex flex-1 relative bg-[#0d1b2e] overflow-hidden">
        <Image
          src="/images/auth-bg.png"
          alt="Plantation Background"
          fill
          className="object-cover opacity-60"
          priority
        />
        <div className="absolute inset-0 bg-gradient-to-t from-[#0d1b2e] via-transparent to-transparent opacity-80" />

        <div className="absolute bottom-16 left-16 right-16">
          <div className="max-w-md">
            <h3 className="text-4xl font-bold text-white mb-6 leading-tight">
              Empowering Agriculture Through Intelligence.
            </h3>
            <div className="h-1.5 w-20 bg-amber-500 rounded-full mb-6" />
            <p className="text-lg text-blue-100/70 leading-relaxed">
              Managing our vast assets with precision and real-time spatial insights.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
