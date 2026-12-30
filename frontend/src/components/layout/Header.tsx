import React from 'react';
import { useLocation } from 'react-router-dom';
import { Menu } from 'lucide-react';

interface HeaderProps {
  isMenuOpen: boolean;
  onToggleMenu: () => void;
  menuButtonRef: React.RefObject<HTMLButtonElement | null>;
}

export const Header: React.FC<HeaderProps> = ({
  isMenuOpen,
  onToggleMenu,
  menuButtonRef,
}) => {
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
    <header className="h-16 bg-zinc-900/40 backdrop-blur-md border-b border-zinc-800 flex items-center justify-between px-4 md:px-8 sticky top-0 z-10">
      <div className="flex items-center space-x-3 min-w-0">
        <button
          ref={menuButtonRef}
          type="button"
          onClick={onToggleMenu}
          aria-label={isMenuOpen ? '메뉴 닫기' : '메뉴 열기'}
          aria-expanded={isMenuOpen}
          aria-controls="app-sidebar"
          className="md:hidden -ml-2 inline-flex items-center justify-center p-2 rounded-md text-zinc-400 hover:text-zinc-100 hover:bg-zinc-800 transition-colors focus:outline-none focus-visible:ring-2 focus-visible:ring-indigo-500 cursor-pointer shrink-0"
        >
          <Menu className="w-5 h-5" aria-hidden="true" />
        </button>
        <span className="text-zinc-500 font-mono text-sm shrink-0">~/</span>
        <h1 className="text-sm font-semibold tracking-tight text-zinc-100 font-mono truncate">
          {getPageTitle().toLowerCase().replace(/\s+/g, '_')}
        </h1>
      </div>
    </header>
  );
};

