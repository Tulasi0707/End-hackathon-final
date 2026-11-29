import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { 
  ShieldCheck, 
  Server, 
  Cpu, 
  Radio, 
  Lock, 
  FileCheck2, 
  Terminal, 
  ArrowRight, 
  CheckCircle2, 
  Activity, 
  Layers, 
  Database,
  Key
} from 'lucide-react';

export default function Landing() {
  const { isAuthenticated, role } = useAuth();
  const navigate = useNavigate();

  const handleStart = () => {
    if (isAuthenticated) {
      if (role === 'ADMIN') {
        navigate('/admin/dashboard');
      } else {
        navigate('/student/dashboard');
      }
    } else {
      navigate('/login');
    }
  };

  const scrollToSection = (id) => {
    const el = document.getElementById(id);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth' });
    }
  };

  return (
    <div style={{ maxWidth: '1280px', margin: '0 auto' }}>
      {/* ===================================================================
          HERO SECTION
          =================================================================== */}
      <section className="landing-hero" id="platform">
        <div>
          <div className="hero-tagline">
            <span className="led-dot orange" />
            <span>PS012 // DISTRIBUTED EXAMINATION ENGINE</span>
          </div>

          <h1 className="hero-heading">
            ENGINEERED FOR<br />
            <span style={{ color: 'var(--accent-orange)' }}>SECURE ASSESSMENT.</span>
          </h1>

          <p className="hero-sub">
            A distributed online examination platform built for secure authentication, 
            high-concurrency assessments, isolated answer key storage, and automated evaluation.
          </p>

          <div className="hero-cta-group">
            <button onClick={handleStart} className="btn btn-primary btn-lg">
              START ASSESSMENT
              <ArrowRight size={16} />
            </button>
            <button onClick={() => scrollToSection('features')} className="btn btn-secondary btn-lg">
              EXPLORE PLATFORM
            </button>
          </div>

          <div style={{ marginTop: '2.5rem', display: 'flex', gap: '2rem', flexWrap: 'wrap', borderTop: '1px solid var(--border-color)', paddingTop: '1.5rem' }}>
            <div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '1.4rem', fontWeight: 800, color: 'var(--text-primary)' }}>
                5 SERVICES
              </div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>
                Spring Boot Microservices
              </div>
            </div>

            <div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '1.4rem', fontWeight: 800, color: 'var(--accent-orange)' }}>
                100% ISOLATED
              </div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>
                Answer Key Cryptography
              </div>
            </div>

            <div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '1.4rem', fontWeight: 800, color: 'var(--led-green)' }}>
                &lt; 2.0s
              </div>
              <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>
                Automated Evaluation
              </div>
            </div>
          </div>
        </div>

        {/* Technical Architecture Visual */}
        <div>
          <div className="architecture-console card-technical">
            <div className="console-header-bar">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span className="led-dot green" />
                <span style={{ fontWeight: 700, color: 'var(--text-primary)' }}>GATEWAY TOPOLOGY MONITOR</span>
              </div>
              <span className="tech-tag">PORT 8080 // ONLINE</span>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              {/* API Gateway Entry */}
              <div style={{
                padding: '0.85rem 1rem',
                border: '1px solid var(--accent-orange)',
                backgroundColor: 'var(--accent-orange-subtle)',
                borderRadius: 'var(--radius-xs)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center'
              }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                  <Radio size={16} color="var(--accent-orange)" />
                  <div>
                    <div style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, fontSize: '0.85rem', color: 'var(--text-primary)' }}>
                      API GATEWAY ROUTER
                    </div>
                    <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.7rem', color: 'var(--text-muted)' }}>
                      http://localhost:8080 • REVERSE PROXY
                    </div>
                  </div>
                </div>
                <span className="badge-status badge-published" style={{ fontSize: '0.7rem' }}>ACTIVE</span>
              </div>

              {/* Service Grid */}
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.65rem' }}>
                <div style={{
                  padding: '0.75rem',
                  backgroundColor: 'var(--bg-surface)',
                  border: '1px solid var(--border-color)',
                  borderRadius: 'var(--radius-xs)'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', marginBottom: '0.25rem' }}>
                    <ShieldCheck size={14} color="var(--accent-orange)" />
                    <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, fontSize: '0.75rem' }}>AUTH SERVICE</span>
                  </div>
                  <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.675rem', color: 'var(--text-muted)' }}>
                    PORT 8081 • JWT / RBAC
                  </div>
                </div>

                <div style={{
                  padding: '0.75rem',
                  backgroundColor: 'var(--bg-surface)',
                  border: '1px solid var(--border-color)',
                  borderRadius: 'var(--radius-xs)'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', marginBottom: '0.25rem' }}>
                    <Layers size={14} color="var(--accent-orange)" />
                    <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, fontSize: '0.75rem' }}>EXAM SERVICE</span>
                  </div>
                  <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.675rem', color: 'var(--text-muted)' }}>
                    PORT 8082 • QUESTION BANK
                  </div>
                </div>

                <div style={{
                  padding: '0.75rem',
                  backgroundColor: 'var(--bg-surface)',
                  border: '1px solid var(--border-color)',
                  borderRadius: 'var(--radius-xs)'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', marginBottom: '0.25rem' }}>
                    <Server size={14} color="var(--accent-orange)" />
                    <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, fontSize: '0.75rem' }}>SUBMISSION SERVICE</span>
                  </div>
                  <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.675rem', color: 'var(--text-muted)' }}>
                    PORT 8083 • SECURE ATTEMPTS
                  </div>
                </div>

                <div style={{
                  padding: '0.75rem',
                  backgroundColor: 'var(--bg-surface)',
                  border: '1px solid var(--border-color)',
                  borderRadius: 'var(--radius-xs)'
                }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', marginBottom: '0.25rem' }}>
                    <Cpu size={14} color="var(--accent-orange)" />
                    <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, fontSize: '0.75rem' }}>EVALUATION CORE</span>
                  </div>
                  <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.675rem', color: 'var(--text-muted)' }}>
                    PORT 8084 • AUTO-GRADING
                  </div>
                </div>
              </div>

              {/* Eureka Service Registry Readout */}
              <div style={{
                padding: '0.65rem 0.85rem',
                backgroundColor: 'var(--bg-surface-elevated)',
                border: '1px dashed var(--border-strong)',
                borderRadius: 'var(--radius-xs)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                fontFamily: 'var(--font-mono)',
                fontSize: '0.725rem'
              }}>
                <span style={{ color: 'var(--text-secondary)' }}>EUREKA DISCOVERY REGISTRY</span>
                <span style={{ color: 'var(--led-green)', fontWeight: 700 }}>PORT 8761 // SYNCED</span>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* ===================================================================
          FEATURES SECTION
          =================================================================== */}
      <section style={{ padding: '4rem 0' }} id="features">
        <div style={{ marginBottom: '2.5rem' }}>
          <div className="hero-tagline" style={{ marginBottom: '0.75rem' }}>
            <span>SYSTEM CAPABILITIES</span>
          </div>
          <h2 style={{ fontFamily: 'var(--font-heading)', fontSize: '2rem', fontWeight: 700, textTransform: 'uppercase' }}>
            INDUSTRIAL-GRADE ARCHITECTURE
          </h2>
          <p style={{ color: 'var(--text-secondary)', maxWidth: '640px', marginTop: '0.35rem' }}>
            Engineered from first principles to provide fault-tolerant assessment orchestration and mathematical evaluation accuracy.
          </p>
        </div>

        <div className="features-grid">
          {/* 01 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">01 // SECURITY</div>
            <h3 className="feature-title">SECURE AUTHENTICATION</h3>
            <p className="feature-desc">
              JWT-based stateless authentication and strict role-based access control (ADMIN and STUDENT separation).
            </p>
          </div>

          {/* 02 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">02 // ARCHITECTURE</div>
            <h3 className="feature-title">DISTRIBUTED ARCHITECTURE</h3>
            <p className="feature-desc">
              Independent microservices for major examination operations: Auth, Exam, Submission, and Evaluation nodes.
            </p>
          </div>

          {/* 03 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">03 // AUTOMATION</div>
            <h3 className="feature-title">AUTOMATED EVALUATION</h3>
            <p className="feature-desc">
              Submissions are evaluated automatically in real time upon exam finalization without human latency.
            </p>
          </div>

          {/* 04 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">04 // ORCHESTRATION</div>
            <h3 className="feature-title">SERVICE DISCOVERY</h3>
            <p className="feature-desc">
              Decoupled microservices communicate through Eureka service discovery and unified API Gateway routing.
            </p>
          </div>

          {/* 05 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">05 // CRYPTOGRAPHY</div>
            <h3 className="feature-title">ANSWER KEY PROTECTION</h3>
            <p className="feature-desc">
              Correct answers are completely isolated from student-facing payloads and validated strictly through backend inter-service calls.
            </p>
          </div>

          {/* 06 */}
          <div className="feature-technical-card card-technical">
            <div className="feature-num">06 // TELEMETRY</div>
            <h3 className="feature-title">REAL-TIME RESULTS</h3>
            <p className="feature-desc">
              Students access official scorecards and evaluation transcripts immediately after attempt completion.
            </p>
          </div>
        </div>
      </section>

      {/* ===================================================================
          HOW IT WORKS PIPELINE
          =================================================================== */}
      <section style={{ padding: '3rem 0', borderTop: '1px solid var(--border-color)' }} id="how-it-works">
        <div style={{ marginBottom: '2.5rem' }}>
          <div className="hero-tagline" style={{ marginBottom: '0.75rem' }}>
            <span>OPERATIONAL WORKFLOW</span>
          </div>
          <h2 style={{ fontFamily: 'var(--font-heading)', fontSize: '2rem', fontWeight: 700, textTransform: 'uppercase' }}>
            EXAMINATION PIPELINE
          </h2>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))', gap: '1.25rem' }}>
          <div className="card">
            <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.75rem', color: 'var(--accent-orange)', fontWeight: 800, marginBottom: '0.5rem' }}>
              PHASE 01
            </div>
            <h4 style={{ fontFamily: 'var(--font-heading)', fontSize: '1rem', textTransform: 'uppercase', marginBottom: '0.5rem' }}>
              EXAM AUTHORING
            </h4>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
              Faculty define schedules, author questions, assign point weighting, and lock answer keys into the Exam Service.
            </p>
          </div>

          <div className="card">
            <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.75rem', color: 'var(--accent-orange)', fontWeight: 800, marginBottom: '0.5rem' }}>
              PHASE 02
            </div>
            <h4 style={{ fontFamily: 'var(--font-heading)', fontSize: '1rem', textTransform: 'uppercase', marginBottom: '0.5rem' }}>
              PUBLISH & DISPATCH
            </h4>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
              Exam is published to the active time window, making question bodies available to verified candidates with answer keys stripped.
            </p>
          </div>

          <div className="card">
            <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.75rem', color: 'var(--accent-orange)', fontWeight: 800, marginBottom: '0.5rem' }}>
              PHASE 03
            </div>
            <h4 style={{ fontFamily: 'var(--font-heading)', fontSize: '1rem', textTransform: 'uppercase', marginBottom: '0.5rem' }}>
              SECURE EXECUTION
            </h4>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
              Candidate starts a timed attempt. Responses are incrementally synced to the Submission Service with strict student-isolation RBAC.
            </p>
          </div>

          <div className="card">
            <div style={{ fontFamily: 'var(--font-mono)', fontSize: '0.75rem', color: 'var(--led-green)', fontWeight: 800, marginBottom: '0.5rem' }}>
              PHASE 04
            </div>
            <h4 style={{ fontFamily: 'var(--font-heading)', fontSize: '1rem', textTransform: 'uppercase', marginBottom: '0.5rem' }}>
              EVALUATION TRANSCRIPT
            </h4>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
              Evaluation Service verifies answers against protected keys, computes score and status (PASS / REVIEW), and renders instant official transcripts.
            </p>
          </div>
        </div>
      </section>

      {/* ===================================================================
          ABOUT / CTA FOOTER SECTION
          =================================================================== */}
      <section style={{ padding: '3.5rem 0 1rem' }} id="about">
        <div className="card card-technical" style={{ padding: '3rem 2rem', textAlign: 'center', backgroundColor: 'var(--bg-chassis)' }}>
          <h2 style={{ fontFamily: 'var(--font-heading)', fontSize: '2.2rem', fontWeight: 700, textTransform: 'uppercase', color: 'var(--text-primary)' }}>
            READY TO COMMENCE ASSESSMENT?
          </h2>
          <p style={{ color: 'var(--text-secondary)', maxWidth: '560px', margin: '0.85rem auto 2rem', fontSize: '1rem' }}>
            Access authorized examination papers or log in as an administrator to manage active assessment cycles.
          </p>

          <div style={{ display: 'flex', justifyContent: 'center', gap: '1rem', flexWrap: 'wrap' }}>
            <Link to="/login" className="btn btn-primary btn-lg">
              LOGIN TO TERMINAL
            </Link>
            <Link to="/signup" className="btn btn-secondary btn-lg">
              CREATE CANDIDATE PROFILE
            </Link>
          </div>
        </div>
      </section>

      {/* Industrial Footer */}
      <footer className="industrial-footer">
        <div className="footer-inner">
          <div>
            <div style={{ fontWeight: 800, color: 'var(--text-primary)', letterSpacing: '0.05em' }}>
              EDUASSESS GLOBAL
            </div>
            <div style={{ fontSize: '0.725rem', color: 'var(--text-muted)', marginTop: '0.2rem' }}>
              PS012 // Distributed Online Examination & Automated Evaluation Engine
            </div>
          </div>

          <div style={{ display: 'flex', gap: '1.5rem', color: 'var(--text-muted)' }}>
            <span>GATEWAY: HTTP://LOCALHOST:8080</span>
            <span>REST API v1.0</span>
            <span>STATUS: NOMINAL</span>
          </div>
        </div>
      </footer>
    </div>
  );
}
