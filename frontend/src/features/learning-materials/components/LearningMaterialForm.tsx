import React, { useState, useEffect } from 'react';
import {
  LEARNING_MATERIAL_TYPES,
  LEARNING_MATERIAL_TYPE_LABELS,
  type LearningMaterial,
  type LearningMaterialCreateRequest,
  type LearningMaterialType,
} from '../types/learningMaterial';

type FormField = 'title' | 'type' | 'url' | 'note';
type FormErrors = Partial<Record<FormField, string>>;

interface LearningMaterialFormProps {
  initialData?: Partial<LearningMaterial>;
  onSubmit: (data: LearningMaterialCreateRequest) => void;
  onCancel: () => void;
  isSubmitting?: boolean;
  submitError?: string | null;
  serverErrors?: FormErrors;
}

const MAX_TITLE_LENGTH = 255;
const MAX_URL_LENGTH = 2048;
const MAX_NOTE_LENGTH = 500;

function isValidHttpUrl(value: string): boolean {
  try {
    const parsed = new URL(value);
    return parsed.protocol === 'http:' || parsed.protocol === 'https:';
  } catch {
    return false;
  }
}

export const LearningMaterialForm: React.FC<LearningMaterialFormProps> = ({
  initialData,
  onSubmit,
  onCancel,
  isSubmitting = false,
  submitError = null,
  serverErrors,
}) => {
  const [title, setTitle] = useState(initialData?.title || '');
  const [type, setType] = useState<LearningMaterialType>(initialData?.type || 'BOOK');
  const [url, setUrl] = useState(initialData?.url || '');
  const [note, setNote] = useState(initialData?.note || '');
  const [errors, setErrors] = useState<FormErrors>({});

  useEffect(() => {
    if (initialData) {
      setTitle(initialData.title || '');
      setType(initialData.type || 'BOOK');
      setUrl(initialData.url || '');
      setNote(initialData.note || '');
    }
  }, [initialData]);

  useEffect(() => {
    if (serverErrors && Object.keys(serverErrors).length > 0) {
      setErrors((prev) => ({ ...prev, ...serverErrors }));
    }
  }, [serverErrors]);

  const clearFieldError = (field: FormField) => {
    if (errors[field]) {
      setErrors((prev) => ({ ...prev, [field]: undefined }));
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();

    const trimmedTitle = title.trim();
    const trimmedUrl = url.trim();
    const trimmedNote = note.trim();

    const newErrors: FormErrors = {};
    if (!trimmedTitle) {
      newErrors.title = '제목을 입력해 주세요.';
    } else if (trimmedTitle.length > MAX_TITLE_LENGTH) {
      newErrors.title = `제목은 최대 ${MAX_TITLE_LENGTH}자까지 입력할 수 있습니다.`;
    }

    if (!type || !LEARNING_MATERIAL_TYPES.includes(type)) {
      newErrors.type = '유형을 선택해 주세요.';
    }

    if (trimmedUrl) {
      if (trimmedUrl.length > MAX_URL_LENGTH) {
        newErrors.url = `URL은 최대 ${MAX_URL_LENGTH}자까지 입력할 수 있습니다.`;
      } else if (!isValidHttpUrl(trimmedUrl)) {
        newErrors.url = 'URL은 http:// 또는 https://로 시작하는 올바른 주소여야 합니다.';
      }
    }

    if (trimmedNote && trimmedNote.length > MAX_NOTE_LENGTH) {
      newErrors.note = `메모는 최대 ${MAX_NOTE_LENGTH}자까지 입력할 수 있습니다.`;
    }

    if (Object.keys(newErrors).length > 0) {
      setErrors(newErrors);
      return;
    }

    onSubmit({
      title: trimmedTitle,
      type,
      url: trimmedUrl ? trimmedUrl : null,
      note: trimmedNote ? trimmedNote : null,
    });
  };

  return (
    <form
      onSubmit={handleSubmit}
      noValidate
      className="space-y-6 max-w-4xl bg-zinc-900 border border-zinc-800 rounded-lg p-6 md:p-8"
    >
      {/* Submit Server Error */}
      {submitError && (
        <div className="bg-red-950/20 border border-red-900/30 p-4 rounded-md text-red-400 text-xs font-mono">
          {submitError}
        </div>
      )}

      {/* Title Input */}
      <div className="space-y-2">
        <div className="flex items-center justify-between">
          <label
            htmlFor="material-title"
            className="block text-xs font-mono font-semibold uppercase tracking-wider text-zinc-400"
          >
            Title <span className="text-red-500">*</span>
          </label>
          <span className="text-[11px] font-mono text-zinc-500">
            {title.trim().length} / {MAX_TITLE_LENGTH}
          </span>
        </div>
        <input
          id="material-title"
          type="text"
          value={title}
          disabled={isSubmitting}
          onChange={(e) => {
            setTitle(e.target.value);
            clearFieldError('title');
          }}
          placeholder="학습 자료 제목을 입력하세요 (예: 이펙티브 자바 3판)"
          className={`w-full bg-zinc-950 border rounded-md p-3.5 text-zinc-100 text-sm focus:outline-none focus:ring-1 focus:ring-indigo-500 focus:border-indigo-500 font-sans transition-all disabled:opacity-50 ${
            errors.title ? 'border-red-500/50 focus:ring-red-500 focus:border-red-500' : 'border-zinc-800'
          }`}
        />
        {errors.title && <p className="text-xs text-red-400 font-mono">{errors.title}</p>}
      </div>

      {/* Type Select & URL Input */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="space-y-2">
          <label
            htmlFor="material-type"
            className="block text-xs font-mono font-semibold uppercase tracking-wider text-zinc-400"
          >
            Type <span className="text-red-500">*</span>
          </label>
          <select
            id="material-type"
            value={type}
            disabled={isSubmitting}
            onChange={(e) => {
              setType(e.target.value as LearningMaterialType);
              clearFieldError('type');
            }}
            className={`w-full bg-zinc-950 border rounded-md p-2.5 text-zinc-200 text-sm focus:outline-none focus:ring-1 focus:ring-indigo-500 focus:border-indigo-500 disabled:opacity-50 ${
              errors.type ? 'border-red-500/50 focus:ring-red-500 focus:border-red-500' : 'border-zinc-800'
            }`}
          >
            {LEARNING_MATERIAL_TYPES.map((materialType) => (
              <option key={materialType} value={materialType}>
                {LEARNING_MATERIAL_TYPE_LABELS[materialType]} ({materialType})
              </option>
            ))}
          </select>
          {errors.type && <p className="text-xs text-red-400 font-mono">{errors.type}</p>}
        </div>

        <div className="space-y-2 md:col-span-2">
          <label
            htmlFor="material-url"
            className="block text-xs font-mono font-semibold uppercase tracking-wider text-zinc-400"
          >
            URL <span className="text-zinc-600 font-normal normal-case">(선택, http/https)</span>
          </label>
          <input
            id="material-url"
            type="url"
            value={url}
            disabled={isSubmitting}
            onChange={(e) => {
              setUrl(e.target.value);
              clearFieldError('url');
            }}
            placeholder="https://example.com/resource"
            className={`w-full bg-zinc-950 border rounded-md p-2.5 text-zinc-100 text-sm focus:outline-none focus:ring-1 focus:ring-indigo-500 focus:border-indigo-500 font-mono transition-all disabled:opacity-50 ${
              errors.url ? 'border-red-500/50 focus:ring-red-500 focus:border-red-500' : 'border-zinc-800'
            }`}
          />
          {errors.url && <p className="text-xs text-red-400 font-mono">{errors.url}</p>}
        </div>
      </div>

      {/* Note Textarea */}
      <div className="space-y-2">
        <div className="flex items-center justify-between">
          <label
            htmlFor="material-note"
            className="block text-xs font-mono font-semibold uppercase tracking-wider text-zinc-400"
          >
            Note <span className="text-zinc-600 font-normal normal-case">(선택)</span>
          </label>
          <span className="text-[11px] font-mono text-zinc-500">
            {note.trim().length} / {MAX_NOTE_LENGTH}
          </span>
        </div>
        <textarea
          id="material-note"
          rows={5}
          value={note}
          disabled={isSubmitting}
          onChange={(e) => {
            setNote(e.target.value);
            clearFieldError('note');
          }}
          placeholder="학습 자료에 대한 간단한 메모를 입력하세요..."
          className={`w-full bg-zinc-950 border rounded-md p-3.5 text-zinc-100 text-sm focus:outline-none focus:ring-1 focus:ring-indigo-500 focus:border-indigo-500 font-sans resize-y transition-all disabled:opacity-50 ${
            errors.note ? 'border-red-500/50 focus:ring-red-500 focus:border-red-500' : 'border-zinc-800'
          }`}
        />
        {errors.note && <p className="text-xs text-red-400 font-mono">{errors.note}</p>}
      </div>

      {/* Form Action Buttons */}
      <div className="flex items-center justify-end space-x-3 pt-4 border-t border-zinc-800/60">
        <button
          type="button"
          onClick={onCancel}
          disabled={isSubmitting}
          className="px-4 py-2 border border-zinc-800 hover:bg-zinc-800 hover:text-zinc-100 rounded text-sm font-medium text-zinc-400 transition-colors duration-150 disabled:opacity-50 cursor-pointer"
        >
          Cancel
        </button>
        <button
          type="submit"
          disabled={isSubmitting}
          className="px-5 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-sm font-medium shadow transition-colors duration-150 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
        >
          {isSubmitting ? 'Saving...' : 'Save Material'}
        </button>
      </div>
    </form>
  );
};
