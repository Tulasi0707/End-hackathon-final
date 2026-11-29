import React from 'react';

export default function LoadingSpinner({ message = 'PROCESSING TELEMETRY...' }) {
  return (
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      justifyContent: 'center',
      padding: '3.5rem 1rem',
      gap: '1.25rem',
      color: 'var(--text-secondary)'
    }}>
      <div style={{
        position: 'relative',
        width: '44px',
        height: '44px',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center'
      }}>
        {/* Outer Ring */}
        <div style={{
          position: 'absolute',
          inset: 0,
          border: '2px solid var(--border-color)',
          borderTopColor: 'var(--accent-orange)',
          borderRadius: 'var(--radius-xs)',
          animation: 'industrial-spin 1s cubic-bezier(0.68, -0.55, 0.27, 1.55) infinite'
        }} />

        {/* Center LED pulse */}
        <div style={{
          width: '8px',
          height: '8px',
          backgroundColor: 'var(--accent-orange)',
          borderRadius: '50%',
          boxShadow: '0 0 10px var(--accent-orange)'
        }} />
      </div>

      <style>{`
        @keyframes industrial-spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
      `}</style>

      <span style={{
        fontFamily: 'var(--font-mono)',
        fontSize: '0.775rem',
        fontWeight: 700,
        letterSpacing: '0.1em',
        textTransform: 'uppercase',
        color: 'var(--text-muted)'
      }}>
        {message}
      </span>
    </div>
  );
}
