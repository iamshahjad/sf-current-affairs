import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "SF Current Affairs — Editorial & AI Admin Panel",
  description:
    "Human-in-the-loop approval workbench, AI draft generator, RSS monitor, and exam analytics for SF Current Affairs.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen bg-[#F8F9FA] text-[#1E293B] antialiased">
        {children}
      </body>
    </html>
  );
}
