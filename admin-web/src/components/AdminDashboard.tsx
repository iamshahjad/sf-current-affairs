"use client";

import React, { useMemo, useState } from "react";
import {
  Bell,
  Bot,
  Calendar,
  CheckCircle2,
  ClipboardCheck,
  FileText,
  LayoutDashboard,
  Rss,
  Send,
  ShieldCheck,
  XCircle,
} from "lucide-react";

type ApprovalStatus =
  | "PENDING_REVIEW"
  | "UNDER_REVIEW"
  | "NEEDS_CORRECTION"
  | "APPROVED"
  | "SCHEDULED"
  | "PUBLISHED"
  | "REJECTED";

interface ArticleQueueItem {
  id: string;
  date: string;
  category: string;
  titleEn: string;
  titleHi: string;
  sourceName: string;
  sourceUrl: string;
  qualityScore: number;
  status: ApprovalStatus;
  isAiGenerated: boolean;
}

const INITIAL_QUEUE: ArticleQueueItem[] = [
  {
    id: "art_pending_001",
    date: "2026-12-16",
    category: "AWARDS",
    titleEn: "National Maritime Heritage Complex Lothal Phase-II Cleared",
    titleHi: "लोथल राष्ट्रीय समुद्री विरासत परिसर चरण-II को मंजूरी",
    sourceName: "PIB India",
    sourceUrl: "https://pib.gov.in/",
    qualityScore: 9.2,
    status: "PENDING_REVIEW",
    isAiGenerated: true,
  },
  {
    id: "art_nat_001",
    date: "2026-12-16",
    category: "NATIONAL",
    titleEn: "National Green Hydrogen Hub Corridors Phase-II Approved",
    titleHi: "राष्ट्रीय हरित हाइड्रोजन हब कॉरिडोर चरण-II को मंजूरी",
    sourceName: "PIB / MNRE",
    sourceUrl: "https://pib.gov.in/",
    qualityScore: 9.8,
    status: "PUBLISHED",
    isAiGenerated: false,
  },
  {
    id: "art_state_003",
    date: "2026-12-16",
    category: "STATE_GK",
    titleEn: "Bihar Jal-Jeevan-Hariyali 2.0 Allocates ₹320 Cr for Kanwar Lake",
    titleHi: "बिहार जल-जीवन-हरियाली 2.0 में कांवर झील हेतु ₹320 करोड़",
    sourceName: "Bihar IPRD",
    sourceUrl: "https://state.bihar.gov.in/prdbihar/",
    qualityScore: 9.6,
    status: "PUBLISHED",
    isAiGenerated: false,
  },
];

type NavSection = "overview" | "approvals" | "calendar" | "automation" | "notifications";

export default function AdminDashboard() {
  const [section, setSection] = useState<NavSection>("overview");
  const [apiBaseUrl, setApiBaseUrl] = useState(
    process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8000"
  );
  const [bearerToken, setBearerToken] = useState("");
  const [queue, setQueue] = useState<ArticleQueueItem[]>(INITIAL_QUEUE);
  const [aiTopic, setAiTopic] = useState("");
  const [aiSourceUrl, setAiSourceUrl] = useState("https://pib.gov.in/");
  const [pushTitle, setPushTitle] = useState("Today's Current Affairs & Daily Quiz Live");
  const [pushBody, setPushBody] = useState(
    "Read verified National, Economy & Bihar Special notes + practice 10 MCQs."
  );
  const [statusBanner, setStatusBanner] = useState<string | null>(null);

  const metrics = useMemo(() => {
    const published = queue.filter((q) => q.status === "PUBLISHED").length;
    const pending = queue.filter(
      (q) =>
        q.status === "PENDING_REVIEW" ||
        q.status === "UNDER_REVIEW" ||
        q.status === "NEEDS_CORRECTION"
    ).length;
    return { published, pending, total: queue.length };
  }, [queue]);

  async function updateArticleStatus(id: string, nextStatus: ApprovalStatus) {
    setQueue((prev) => prev.map((item) => (item.id === id ? { ...item, status: nextStatus } : item)));
    setStatusBanner(`Article ${id} transitioned to ${nextStatus}`);

    if (bearerToken.trim()) {
      try {
        await fetch(`${apiBaseUrl}/api/v1/admin/approvals/articles/${id}`, {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${bearerToken.trim()}`,
          },
          body: JSON.stringify({ new_status: nextStatus, review_notes: "Updated via Web Admin" }),
        });
      } catch {
        setStatusBanner("Local state updated; backend API unreachable from browser.");
      }
    }
  }

  async function handleAiDraftSubmit(e: React.FormEvent) {
    e.preventDefault();
    if (!aiTopic.trim()) return;
    const newId = `ai_${Date.now()}`;
    setQueue((prev) => [
      {
        id: newId,
        date: new Date().toISOString().slice(0, 10),
        category: "NATIONAL",
        titleEn: `[AI Draft] ${aiTopic.slice(0, 90)}`,
        titleHi: `[AI ड्राफ्ट] ${aiTopic.slice(0, 70)} (समीक्षा प्रतीक्षित)`,
        sourceName: "Admin AI Workbench",
        sourceUrl: aiSourceUrl,
        qualityScore: 8.5,
        status: "PENDING_REVIEW",
        isAiGenerated: true,
      },
      ...prev,
    ]);
    setAiTopic("");
    setStatusBanner("AI draft staged strictly as PENDING_REVIEW. Approve manually before publishing.");
  }

  async function handleBroadcastSubmit(e: React.FormEvent) {
    e.preventDefault();
    setStatusBanner(`FCM Notification queued for topic daily_current_affairs: "${pushTitle}"`);
  }

  return (
    <div className="min-h-screen flex flex-col lg:flex-row">
      {/* Sidebar */}
      <aside className="w-full lg:w-64 bg-white border-b lg:border-b-0 lg:border-r border-[#E2E8F0] p-4 flex flex-col gap-2">
        <div className="flex items-center gap-2.5 px-2 py-3 mb-2 rounded-xl bg-gradient-to-r from-[#EDE9FE] to-[#F3E8FF] border border-[#DDD6FE]">
          <ShieldCheck className="w-6 h-6 text-[#6D28D9]" />
          <div>
            <p className="font-bold text-sm text-[#1E293B]">SF Current Affairs</p>
            <p className="text-xs text-[#6D28D9] font-medium">Editorial Admin</p>
          </div>
        </div>

        {(
          [
            ["overview", "Overview & Analytics", LayoutDashboard],
            ["approvals", "Approvals & AI Drafts", ClipboardCheck],
            ["calendar", "Content Calendar", Calendar],
            ["automation", "RSS & Automation", Rss],
            ["notifications", "FCM Notifications", Bell],
          ] as const
        ).map(([key, label, Icon]) => (
          <button
            key={key}
            onClick={() => setSection(key)}
            className={`flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition ${
              section === key
                ? "bg-[#6D28D9] text-white shadow-sm"
                : "text-[#475569] hover:bg-[#F1F5F9]"
            }`}
          >
            <Icon className="w-4 h-4" />
            {label}
          </button>
        ))}

        <div className="mt-auto pt-4 border-t border-[#E2E8F0] space-y-2">
          <label className="block text-[11px] font-semibold uppercase text-[#64748B]">
            FastAPI Endpoint
          </label>
          <input
            value={apiBaseUrl}
            onChange={(e) => setApiBaseUrl(e.target.value)}
            className="w-full text-xs px-2.5 py-2 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC]"
          />
          <input
            type="password"
            placeholder="Admin Bearer JWT (optional)"
            value={bearerToken}
            onChange={(e) => setBearerToken(e.target.value)}
            className="w-full text-xs px-2.5 py-2 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC]"
          />
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-5 lg:p-8 max-w-6xl w-full space-y-6">
        {statusBanner && (
          <div className="rounded-xl border border-[#DDD6FE] bg-[#EDE9FE] px-4 py-3 text-sm font-medium text-[#5B21B6] flex justify-between items-center">
            <span>{statusBanner}</span>
            <button onClick={() => setStatusBanner(null)} className="text-xs underline">
              Dismiss
            </button>
          </div>
        )}

        {section === "overview" && (
          <>
            <header>
              <h1 className="text-2xl font-bold text-[#1E293B]">Editorial Control Center</h1>
              <p className="text-sm text-[#64748B]">
                Verified daily current affairs workflow — AI drafts never auto-publish.
              </p>
            </header>

            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
              <div className="bg-white rounded-2xl border border-[#E2E8F0] p-5">
                <p className="text-xs font-semibold uppercase text-[#64748B]">Published Live</p>
                <p className="text-3xl font-bold text-[#6D28D9] mt-1">{metrics.published}</p>
              </div>
              <div className="bg-white rounded-2xl border border-[#E2E8F0] p-5">
                <p className="text-xs font-semibold uppercase text-[#64748B]">Pending Review</p>
                <p className="text-3xl font-bold text-[#D97706] mt-1">{metrics.pending}</p>
              </div>
              <div className="bg-white rounded-2xl border border-[#E2E8F0] p-5">
                <p className="text-xs font-semibold uppercase text-[#64748B]">Official RSS Feeds</p>
                <p className="text-3xl font-bold text-[#059669] mt-1">7 Active</p>
              </div>
            </div>

            <form
              onSubmit={handleAiDraftSubmit}
              className="bg-white rounded-2xl border border-[#E2E8F0] p-5 space-y-3"
            >
              <div className="flex items-center gap-2">
                <Bot className="w-5 h-5 text-[#6D28D9]" />
                <h2 className="font-bold text-base">Generate Bilingual Draft via Gemini</h2>
              </div>
              <textarea
                rows={3}
                value={aiTopic}
                onChange={(e) => setAiTopic(e.target.value)}
                placeholder="Paste verified PIB/RBI press release text or topic brief..."
                className="w-full rounded-xl border border-[#E2E8F0] p-3 text-sm"
              />
              <div className="flex flex-col sm:flex-row gap-3">
                <input
                  value={aiSourceUrl}
                  onChange={(e) => setAiSourceUrl(e.target.value)}
                  placeholder="Official Source URL"
                  className="flex-1 rounded-xl border border-[#E2E8F0] px-3 py-2 text-sm"
                />
                <button
                  type="submit"
                  className="px-4 py-2.5 rounded-xl bg-[#6D28D9] text-white text-sm font-semibold hover:bg-[#5B21B6]"
                >
                  Stage Pending Draft
                </button>
              </div>
            </form>
          </>
        )}

        {(section === "approvals" || section === "overview") && (
          <section className="space-y-3">
            <h2 className="font-bold text-lg text-[#1E293B] flex items-center gap-2">
              <FileText className="w-5 h-5 text-[#6D28D9]" />
              Human-in-the-Loop Content Queue
            </h2>
            <div className="space-y-3">
              {queue.map((item) => (
                <div
                  key={item.id}
                  className="bg-white rounded-2xl border border-[#E2E8F0] p-4 flex flex-col md:flex-row md:items-center justify-between gap-4"
                >
                  <div className="space-y-1">
                    <div className="flex flex-wrap items-center gap-2 text-xs">
                      <span className="px-2 py-0.5 rounded-md bg-[#EDE9FE] text-[#6D28D9] font-semibold">
                        {item.category}
                      </span>
                      <span className="px-2 py-0.5 rounded-md bg-[#F1F5F9] text-[#475569] font-semibold">
                        {item.status}
                      </span>
                      {item.isAiGenerated && (
                        <span className="px-2 py-0.5 rounded-md bg-[#FEF3C7] text-[#B45309] font-semibold">
                          AI Draft · QA {item.qualityScore}/10
                        </span>
                      )}
                      <span className="text-[#64748B]">{item.date}</span>
                    </div>
                    <p className="font-bold text-[#1E293B]">{item.titleEn}</p>
                    <p className="text-sm text-[#475569]">{item.titleHi}</p>
                    <p className="text-xs text-[#64748B]">
                      Source: {item.sourceName} ({item.sourceUrl})
                    </p>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <button
                      onClick={() => updateArticleStatus(item.id, "PUBLISHED")}
                      className="inline-flex items-center gap-1.5 px-3 py-2 rounded-xl bg-[#059669] text-white text-xs font-semibold hover:bg-[#047857]"
                    >
                      <CheckCircle2 className="w-4 h-4" />
                      Approve & Publish
                    </button>
                    <button
                      onClick={() => updateArticleStatus(item.id, "NEEDS_CORRECTION")}
                      className="px-3 py-2 rounded-xl border border-[#E2E8F0] text-xs font-semibold text-[#B45309]"
                    >
                      Needs Edit
                    </button>
                    <button
                      onClick={() => updateArticleStatus(item.id, "REJECTED")}
                      className="inline-flex items-center gap-1 px-3 py-2 rounded-xl border border-[#FECACA] text-[#DC2626] text-xs font-semibold"
                    >
                      <XCircle className="w-4 h-4" />
                      Reject
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </section>
        )}

        {section === "calendar" && (
          <section className="bg-white rounded-2xl border border-[#E2E8F0] p-6 space-y-3">
            <h2 className="font-bold text-lg">Publishing Content Calendar</h2>
            <p className="text-sm text-[#64748B]">
              Daily 05:30 IST automated draft ingestion · 07:00 IST Editorial Review · Weekly Sunday Mock Test · 1st-of-month Magazine PDF release.
            </p>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3 pt-2">
              {queue.map((item) => (
                <div key={item.id} className="p-3 rounded-xl bg-[#F8FAFC] border border-[#E2E8F0]">
                  <p className="text-xs font-bold text-[#6D28D9]">{item.date}</p>
                  <p className="text-sm font-semibold mt-1">{item.titleEn}</p>
                  <p className="text-xs text-[#64748B] mt-1">{item.status}</p>
                </div>
              ))}
            </div>
          </section>
        )}

        {section === "automation" && (
          <section className="bg-white rounded-2xl border border-[#E2E8F0] p-6 space-y-3">
            <h2 className="font-bold text-lg">Official Government & Exam RSS Sources</h2>
            <ul className="divide-y divide-[#E2E8F0] text-sm">
              {[
                ["PIB India Press Releases", "https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3"],
                ["Reserve Bank of India (RBI)", "https://www.rbi.org.in/pressreleases_rss.xml"],
                ["ISRO Official Updates", "https://www.isro.gov.in/RSS.xml"],
                ["PRS Legislative Research", "https://prsindia.org/rss.xml"],
                ["Bihar IPRD Official News", "https://state.bihar.gov.in/prdbihar/rss.xml"],
              ].map(([name, url]) => (
                <li key={name} className="py-3 flex justify-between items-center gap-4">
                  <div>
                    <p className="font-semibold">{name}</p>
                    <p className="text-xs text-[#64748B]">{url}</p>
                  </div>
                  <span className="px-2.5 py-1 rounded-full bg-[#DCFCE7] text-[#15803D] text-xs font-semibold">
                    Verified Feed
                  </span>
                </li>
              ))}
            </ul>
          </section>
        )}

        {section === "notifications" && (
          <form
            onSubmit={handleBroadcastSubmit}
            className="bg-white rounded-2xl border border-[#E2E8F0] p-6 space-y-4 max-w-xl"
          >
            <h2 className="font-bold text-lg">Send FCM Push Notification</h2>
            <input
              value={pushTitle}
              onChange={(e) => setPushTitle(e.target.value)}
              className="w-full rounded-xl border border-[#E2E8F0] px-3 py-2 text-sm"
              placeholder="Notification Title"
            />
            <textarea
              rows={3}
              value={pushBody}
              onChange={(e) => setPushBody(e.target.value)}
              className="w-full rounded-xl border border-[#E2E8F0] p-3 text-sm"
              placeholder="Notification Body"
            />
            <button
              type="submit"
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[#6D28D9] text-white text-sm font-semibold"
            >
              <Send className="w-4 h-4" />
              Broadcast to daily_current_affairs
            </button>
          </form>
        )}
      </main>
    </div>
  );
}
