import { useEffect, useId, type ReactNode } from 'react';
import { createPortal } from 'react-dom';

interface Props {
  children: ReactNode;
  onClose: () => void;
  label: string;
}

export default function AdminPageDialog({ children, onClose, label }: Props) {
  const id = useId();
  useEffect(() => {
    const previous = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    return () => { document.body.style.overflow = previous; };
  }, []);
  const host = document.querySelector('.admin-wrapper');
  if (!host) return null;
  return createPortal(
    <div className="modal active admin-page-dialog-overlay" onClick={onClose}
      role="dialog" aria-modal="true" aria-label={label} id={id}>
      {children}
    </div>, host,
  );
}
