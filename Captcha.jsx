import React, { useState, useEffect, useCallback, useImperativeHandle, forwardRef } from 'react';
import { RotateCw, ShieldCheck } from 'lucide-react';

const Captcha = forwardRef(({ value, onChange, onAnswerChange }, ref) => {
  const [question, setQuestion] = useState('');
  const [correctAnswer, setCorrectAnswer] = useState(null);
  const [isRotating, setIsRotating] = useState(false);

  const generateCaptcha = useCallback(() => {
    setIsRotating(true);
    setTimeout(() => setIsRotating(false), 450);

    // Randomly pick operation: addition, subtraction, or multiplication
    const ops = ['+', '-', '×'];
    const op = ops[Math.floor(Math.random() * ops.length)];

    let a, b, ans;
    if (op === '+') {
      a = Math.floor(Math.random() * 12) + 2; // 2 to 13
      b = Math.floor(Math.random() * 10) + 1; // 1 to 10
      ans = a + b;
    } else if (op === '-') {
      a = Math.floor(Math.random() * 12) + 8; // 8 to 19
      b = Math.floor(Math.random() * (a - 1)) + 1; // 1 to a-1 (always positive)
      ans = a - b;
    } else {
      a = Math.floor(Math.random() * 6) + 2; // 2 to 7
      b = Math.floor(Math.random() * 5) + 2; // 2 to 6
      ans = a * b;
    }

    const pad = (n) => String(n).padStart(2, '0');
    const questionStr = `${pad(a)} ${op} ${pad(b)} = ?`;

    setQuestion(questionStr);
    setCorrectAnswer(ans);

    if (onAnswerChange) {
      onAnswerChange(String(ans));
    }
  }, [onAnswerChange]);

  useEffect(() => {
    generateCaptcha();
  }, [generateCaptcha]);

  useImperativeHandle(ref, () => ({
    refresh: generateCaptcha,
    getExpectedAnswer: () => (correctAnswer !== null ? String(correctAnswer) : ''),
    isCorrect: (userAns) => {
      if (userAns === undefined || userAns === null || String(userAns).trim() === '') return false;
      return Number(String(userAns).trim()) === correctAnswer;
    },
  }), [generateCaptcha, correctAnswer]);

  return (
    <div style={{
      backgroundColor: 'var(--bg-recessed)',
      borderRadius: 'var(--radius-md)',
      boxShadow: 'var(--shadow-recessed)',
      padding: '1.25rem',
      border: '1px solid rgba(255, 255, 255, 0.4)',
      position: 'relative'
    }}>
      {/* Title */}
      <div style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        marginBottom: '0.85rem'
      }}>
        <div style={{
          display: 'flex',
          alignItems: 'center',
          gap: '0.45rem',
          fontFamily: 'var(--font-mono)',
          fontSize: '0.75rem',
          fontWeight: 800,
          letterSpacing: '0.08em',
          color: 'var(--text-secondary)',
          textTransform: 'uppercase'
        }}>
          <ShieldCheck size={14} style={{ color: 'var(--accent-orange)' }} />
          <span>SECURITY CHECK</span>
        </div>
        <span className="tech-tag" style={{ fontSize: '0.65rem', padding: '0.2rem 0.5rem' }}>
          LOCAL VERIFICATION
        </span>
      </div>

      {/* LCD Arithmetic Display */}
      <div style={{
        backgroundColor: '#2d3436',
        borderRadius: 'var(--radius-sm)',
        padding: '0.9rem 1.25rem',
        textAlign: 'center',
        marginBottom: '1rem',
        boxShadow: 'inset 3px 3px 8px rgba(0, 0, 0, 0.6), inset -2px -2px 4px rgba(255, 255, 255, 0.08)',
        border: '1px solid rgba(0, 0, 0, 0.3)'
      }}>
        <div style={{
          fontFamily: 'var(--font-mono)',
          fontSize: '1.65rem',
          fontWeight: 800,
          letterSpacing: '0.2em',
          color: '#ffffff',
          textShadow: '0 0 10px rgba(255, 255, 255, 0.5)'
        }}>
          {question || '00 + 00 = ?'}
        </div>
      </div>

      {/* Input slot and Refresh button */}
      <div style={{ display: 'flex', gap: '0.65rem', alignItems: 'center' }}>
        <input
          id="captcha-answer"
          type="number"
          className="form-control font-mono"
          placeholder="Enter Answer"
          value={value}
          onChange={onChange}
          autoComplete="off"
          required
          style={{
            flex: 1,
            letterSpacing: '0.1em',
            fontWeight: 700,
            fontSize: '1rem',
            textAlign: 'center'
          }}
        />

        <button
          type="button"
          onClick={generateCaptcha}
          className="btn btn-secondary"
          title="Regenerate CAPTCHA Challenge"
          style={{
            minHeight: '48px',
            width: '48px',
            padding: 0,
            display: 'inline-flex',
            alignItems: 'center',
            justifyContent: 'center',
            borderRadius: 'var(--radius-md)'
          }}
        >
          <RotateCw
            size={18}
            style={{
              transform: isRotating ? 'rotate(360deg)' : 'none',
              transition: 'transform 0.45s ease',
              color: 'var(--text-primary)'
            }}
          />
        </button>
      </div>

      {/* Status indicator footer */}
      <div style={{
        display: 'flex',
        alignItems: 'center',
        gap: '0.45rem',
        marginTop: '0.85rem',
        fontFamily: 'var(--font-mono)',
        fontSize: '0.72rem',
        fontWeight: 700,
        color: 'var(--text-muted)',
        letterSpacing: '0.06em',
        textTransform: 'uppercase'
      }}>
        <span className="led-dot amber" />
        <span>STATUS: VERIFICATION REQUIRED</span>
      </div>
    </div>
  );
});

export default Captcha;
