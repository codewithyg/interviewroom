import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Calendar, ExternalLink } from 'lucide-react';
import type { LearningMaterial } from '../types/learningMaterial';
import { Badge } from '../../../components/ui/Badge';

interface LearningMaterialTableProps {
  materials: LearningMaterial[];
  canCreate?: boolean;
}

export const LearningMaterialTable: React.FC<LearningMaterialTableProps> = ({
  materials,
  canCreate = false,
}) => {
  const location = useLocation();
  const detailLinkState = { from: `${location.pathname}${location.search}` };

  const formatDate = (dateString: string) => {
    if (!dateString) return '-';
    return new Date(dateString).toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    });
  };

  if (materials.length === 0) {
    return (
      <div className="text-center py-12 bg-zinc-900/30 border border-zinc-800 border-dashed rounded-lg">
        <p className="text-zinc-500 text-sm">등록된 학습 자료가 없습니다.</p>
        {canCreate && (
          <Link
            to="/learning-materials/new"
            className="mt-3 inline-flex items-center text-xs text-indigo-400 hover:text-indigo-300 font-medium"
          >
            첫 번째 학습 자료 등록하기 &rarr;
          </Link>
        )}
      </div>
    );
  }

  return (
    <div className="bg-zinc-900 border border-zinc-800 rounded-lg overflow-hidden shadow-sm">
      <div className="overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="bg-zinc-950/80 border-b border-zinc-800 text-xs text-zinc-400">
              <th className="py-3.5 pl-5 pr-4 font-semibold text-left whitespace-nowrap">제목</th>
              <th className="py-3.5 px-3 font-semibold text-center w-24 whitespace-nowrap">유형</th>
              <th className="py-3.5 px-3 font-semibold text-center w-36 whitespace-nowrap">등록일</th>
              <th className="py-3.5 pl-3 pr-5 font-semibold text-right w-32 whitespace-nowrap">관리</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-800/60 text-sm">
            {materials.map((material) => (
              <tr key={material.id} className="hover:bg-zinc-850/40 transition-colors duration-150 group">
                <td className="py-3.5 pl-5 pr-4 text-left align-middle min-w-[240px] max-w-xl">
                  <Link
                    to={`/learning-materials/${material.id}`}
                    state={detailLinkState}
                    className="text-zinc-200 font-medium hover:text-indigo-400 transition-colors duration-150 leading-snug line-clamp-2 break-words"
                    title={material.title}
                  >
                    {material.title}
                  </Link>
                </td>
                <td className="py-3.5 px-3 text-center align-middle whitespace-nowrap">
                  <Badge type="learningMaterialType" value={material.type} />
                </td>
                <td className="py-3.5 px-3 text-center align-middle text-zinc-400 font-mono text-xs whitespace-nowrap tabular-nums">
                  <span className="inline-flex items-center justify-center gap-1.5">
                    <Calendar className="w-3.5 h-3.5 text-zinc-600 shrink-0" />
                    {formatDate(material.createdAt)}
                  </span>
                </td>
                <td className="py-3.5 pl-3 pr-5 text-right align-middle whitespace-nowrap">
                  <Link
                    to={`/learning-materials/${material.id}`}
                    state={detailLinkState}
                    className="inline-flex items-center gap-1 text-xs text-indigo-400 hover:text-indigo-300 font-medium bg-indigo-500/10 group-hover:bg-indigo-500/15 border border-indigo-500/20 px-2.5 py-1 rounded transition-colors duration-150"
                  >
                    <span>상세 보기</span>
                    <ExternalLink className="w-3 h-3" />
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
