import React, { useEffect, useRef } from "react";
import { Link, NavLink, useMatch } from "react-router-dom";
import { LayoutDashboard, FileText, PlusCircle, BookOpen, X } from "lucide-react";

const FOCUSABLE_SELECTOR =
  'a[href], button:not([disabled]), input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';

interface SidebarProps {
  id?: string;
  isOpen: boolean;
  onClose: () => void;
}

export const Sidebar: React.FC<SidebarProps> = ({ id, isOpen, onClose }) => {
  const isNewQuestionPage = Boolean(useMatch({ path: "/questions/new", end: true }));
  const sidebarRef = useRef<HTMLElement>(null);
  const closeButtonRef = useRef<HTMLButtonElement>(null);

  useEffect(() => {
    if (!isOpen) {
      return;
    }

    const frameId = requestAnimationFrame(() => {
      closeButtonRef.current?.focus();
    });

    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key !== "Tab") {
        return;
      }

      const container = sidebarRef.current;
      if (!container) {
        return;
      }

      const focusable = Array.from(container.querySelectorAll<HTMLElement>(FOCUSABLE_SELECTOR));
      if (focusable.length === 0) {
        return;
      }

      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      const active = document.activeElement as HTMLElement | null;

      if (event.shiftKey) {
        if (!active || !container.contains(active) || active === first) {
          event.preventDefault();
          last.focus();
        }
      } else {
        if (!active || !container.contains(active) || active === last) {
          event.preventDefault();
          first.focus();
        }
      }
    };

    document.addEventListener("keydown", handleKeyDown);
    return () => {
      cancelAnimationFrame(frameId);
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [isOpen]);

  const menuItems = [
    { path: "/", name: "대시보드", icon: LayoutDashboard },
    { path: "/questions", name: "질문 목록", icon: FileText },
    { path: "/questions/new", name: "질문 등록", icon: PlusCircle },
    { path: "/learning-materials", name: "학습 자료", icon: BookOpen },
  ];

  return (
    <aside
      ref={sidebarRef}
      id={id}
      role={isOpen ? "dialog" : undefined}
      aria-modal={isOpen ? true : undefined}
      aria-label={isOpen ? "내비게이션 메뉴" : undefined}
      className={`fixed inset-y-0 left-0 z-50 w-64 max-w-[80vw] bg-zinc-950 border-r border-zinc-800 flex flex-col h-screen transition-transform duration-200 ease-out md:sticky md:top-0 md:inset-auto md:z-auto md:max-w-none md:translate-x-0 md:visible md:pointer-events-auto md:transition-none shrink-0 ${
        isOpen
          ? "translate-x-0 visible pointer-events-auto"
          : "-translate-x-full invisible pointer-events-none"
      }`}
    >
      {/* Brand Logo / Title */}
      <div className="h-16 border-b border-zinc-800 flex items-center justify-between pl-6 pr-3 md:pr-6">
        <Link
          to="/"
          onClick={onClose}
          className="flex items-center space-x-3 rounded-sm focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500"
        >
          <img
            src="/interviewroom-logo.png"
            alt=""
            width={28}
            height={28}
            className="h-7 w-7 shrink-0 rounded-sm object-contain"
          />
          <span className="font-bold text-lg tracking-tight text-zinc-100 font-mono">
            INTERVIEW<span className="text-indigo-400">ROOM</span>
          </span>
        </Link>

        <button
          ref={closeButtonRef}
          type="button"
          onClick={onClose}
          aria-label="메뉴 닫기"
          className="md:hidden inline-flex items-center justify-center p-2 rounded-md text-zinc-400 hover:text-zinc-100 hover:bg-zinc-800 transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500 cursor-pointer"
        >
          <X className="w-5 h-5" aria-hidden="true" />
        </button>
      </div>

      {/* Navigation Menu */}
      <nav className="flex-1 px-4 py-6 space-y-1.5 overflow-y-auto">
        {menuItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.path}
              to={item.path}
              onClick={onClose}
              className={({ isActive }) =>
                `flex items-center space-x-3 px-3 py-2 rounded-md text-sm font-medium transition-all duration-150 border ${
                  isActive
                    ? "bg-indigo-950/40 text-indigo-300 border-indigo-500/30"
                    : "text-zinc-400 border-transparent hover:bg-zinc-900 hover:text-zinc-200"
                }`
              }
              end={item.path === "/" || (item.path === "/questions" && isNewQuestionPage)}
            >
              <Icon className="w-4 h-4 shrink-0" />
              <span>{item.name}</span>
            </NavLink>
          );
        })}
      </nav>
    </aside>
  );
};
