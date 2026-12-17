import React from 'react';
import { useLocation } from 'react-router-dom';

interface HeaderProps {
  questionsCount?: number;
}

export const Header: React.FC<HeaderProps> = () => {
  const location = useLocation();

  const getPageTitle = () => {
    const path = location.pathname;
    if (path === '/') return 'Dashboard';
    if (path === '/questions') return 'Question List';
    if (path === '/questions/new') return 'Create Question';
    if (path === '/learning-materials') return 'Learning Materials';
    if (path === '/learning-materials/new') return 'Create Learning Material';
    if (path.startsWith('/learning-materials/') && path.endsWith('/edit')) return 'Edit Learning Material';
    if (path.startsWith('/learning-materials/')) return 'Learning Material Detail';
    if (path.endsWith('/edit')) return 'Edit Question';
    if (path.startsWith('/questions/')) return 'Question Detail';
    return 'InterviewRoom';
  };

  return (
    <header className="h-16 bg-zinc-900/40 backdrop-blur-md border-b border-zinc-800 flex items-center justify-between px-8 sticky top-0 z-10">
      <div className="flex items-center space-x-3">
        <span className="text-zinc-500 font-mono text-sm">~/</span>
        <h1 className="text-sm font-semibold tracking-tight text-zinc-100 font-mono">
          {getPageTitle().toLowerCase().replace(/\s+/g, '_')}
        </h1>
      </div>
    </header>
  );
};

