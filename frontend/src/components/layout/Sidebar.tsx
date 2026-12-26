import React from 'react';
import { Link, NavLink, useMatch } from 'react-router-dom';
import { LayoutDashboard, FileText, PlusCircle, BookOpen, Terminal } from 'lucide-react';

export const Sidebar: React.FC = () => {
  const isNewQuestionPage = Boolean(useMatch({ path: '/questions/new', end: true }));

  const menuItems = [
    { path: '/', name: '대시보드', icon: LayoutDashboard },
    { path: '/questions', name: '질문 목록', icon: FileText },
    { path: '/questions/new', name: '질문 등록', icon: PlusCircle },
    { path: '/learning-materials', name: '학습 자료', icon: BookOpen },
  ];

  return (
    <aside className="w-64 bg-zinc-950 border-r border-zinc-800 flex flex-col h-screen sticky top-0">
      {/* Brand Logo / Title */}
      <Link
        to="/"
        className="h-16 border-b border-zinc-800 flex items-center px-6 space-x-3 focus:outline-none focus-visible:ring-2 focus-visible:ring-inset focus-visible:ring-indigo-500"
      >
        <Terminal className="w-5 h-5 text-indigo-400" />
        <span className="font-bold text-lg tracking-tight text-zinc-100 font-mono">
          INTERVIEW<span className="text-indigo-400">ROOM</span>
        </span>
      </Link>

      {/* Navigation Menu */}
      <nav className="flex-1 px-4 py-6 space-y-1.5 overflow-y-auto">
        {menuItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) =>
                `flex items-center space-x-3 px-3 py-2 rounded-md text-sm font-medium transition-all duration-150 border ${
                  isActive
                    ? 'bg-indigo-950/40 text-indigo-300 border-indigo-500/30'
                    : 'text-zinc-400 border-transparent hover:bg-zinc-900 hover:text-zinc-200'
                }`
              }
              end={item.path === '/' || (item.path === '/questions' && isNewQuestionPage)}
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

