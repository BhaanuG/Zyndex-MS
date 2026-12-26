import { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router';
import { motion, AnimatePresence } from 'motion/react';
import { BookOpen, Mail, Lock, User, ArrowRight, Menu, X, Eye, EyeOff, KeyRound, CheckCircle2, Loader2, ShieldAlert, AlertCircle } from 'lucide-react';
import authService from '@/services/api/authService';
import apiClient from '@/services/api/apiClient';

// Loader Component with Book Animation
function SubmissionLoader({ message }) {
  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm"
    >
      <motion.div
        initial={{ scale: 0.9, y: 20 }}
        animate={{ scale: 1, y: 0 }}
        className="bg-white rounded-3xl shadow-2xl p-12 max-w-md mx-4 text-center depth-3d-float"
      >
        {/* Rotating Book Icon */}
        <motion.div
          className="mb-6 inline-block"
          animate={{ rotateY: 360 }}
          transition={{
            duration: 3,
            repeat: Infinity,
            ease: "linear"
          }}
        >
          <div className="w-20 h-20 bg-gradient-to-br from-orange-500 to-red-600 rounded-2xl flex items-center justify-center shadow-lg">
            <BookOpen className="size-10 text-white" />
          </div>
        </motion.div>

        {/* Message */}
        <h3 className="text-2xl font-bold text-slate-900 mb-3">
          Processing Your Request
        </h3>
        <p className="text-slate-600 leading-relaxed mb-6">
          {message}
        </p>

        {/* Loading Dots */}
        <div className="flex items-center justify-center gap-2">
          <motion.div
            className="w-2 h-2 bg-orange-600 rounded-full"
            animate={{ y: [0, -10, 0] }}
            transition={{ duration: 0.6, repeat: Infinity, delay: 0 }}
          />
          <motion.div
            className="w-2 h-2 bg-orange-600 rounded-full"
            animate={{ y: [0, -10, 0] }}
            transition={{ duration: 0.6, repeat: Infinity, delay: 0.2 }}
          />
          <motion.div
            className="w-2 h-2 bg-orange-600 rounded-full"
            animate={{ y: [0, -10, 0] }}
            transition={{ duration: 0.6, repeat: Infinity, delay: 0.4 }}
          />
        </div>
      </motion.div>
    </motion.div>
  );
}

export default function ForgotPassword() {
  const navigate = useNavigate();
  const [userType, setUserType] = useState('user'); // 'user' or 'admin'
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [otpVerified, setOtpVerified] = useState(false);
  const [otpProof, setOtpProof] = useState('');
  const [otpSending, setOtpSending] = useState(false);
  const [otpCountdown, setOtpCountdown] = useState(0);
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [showLoader, setShowLoader] = useState(false);
  const [loaderMessage, setLoaderMessage] = useState('');
  const [isMaintenanceActive, setIsMaintenanceActive] = useState(false);
  const [showMaintenanceModal, setShowMaintenanceModal] = useState(true);

  // OTP Countdown timer
  useEffect(() => {
    if (otpCountdown <= 0) return;
    const timer = setInterval(() => {
      setOtpCountdown((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => clearInterval(timer);
  }, [otpCountdown]);

  useEffect(() => {
    apiClient.get('/users/maintenance-mode')
      .then(res => {
        // Only block password reset if maintenance has officially commenced (after the 15-minute preparation period)
        if (res?.isOfficiallyActive || (res?.maintenanceMode && !res?.scheduledAt)) {
          setIsMaintenanceActive(true);
        } else {
          setIsMaintenanceActive(false);
        }
      })
      .catch(() => {});
  }, []);

  // Password strength calculation
  const getPasswordStrength = (password) => {
    if (!password) return { text: '', color: '' };
    
    let strength = 0;
    if (password.length >= 8) strength++;
    if (password.length >= 12) strength++;
    if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength++;
    if (/[0-9]/.test(password)) strength++;
    if (/[^a-zA-Z0-9]/.test(password)) strength++;

    if (strength <= 2) return { text: 'Weak', color: 'text-red-600' };
    if (strength <= 3) return { text: 'Fair', color: 'text-orange-600' };
    if (strength <= 4) return { text: 'Good', color: 'text-amber-600' };
    return { text: 'Strong', color: 'text-green-600' };
  };

  const passwordStrength = getPasswordStrength(newPassword);

  const [successMessage, setSuccessMessage] = useState('');

  const lookupAccount = async (targetEmail = email, targetRole = userType) => {
    const checkEmail = (targetEmail || '').trim();
    if (!checkEmail) {
      setFullName('');
      return;
    }
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(checkEmail)) {
      return;
    }

    try {
      const account = await authService.getAccountDetails(checkEmail, targetRole);
      setFullName(account.fullName || '');
      setError('');
    } catch (err) {
      setFullName('');
      const msg = err.message || '';
      if (msg.includes('administrative') || msg.includes('user')) {
        setError(msg);
      } else {
        setError(targetRole === 'admin'
          ? 'This account is not registered as admin or does not exist.'
          : 'This account is not registered as user or does not exist.');
      }
    }
  };

  const handleUserTypeChange = (newType) => {
    setUserType(newType);
    setError('');
    setOtpVerified(false); setOtpProof('');
    setOtp('');
    if (email) {
      lookupAccount(email, newType);
    }
  };

  const sendOtp = async () => {
    if (otpSending || otpCountdown > 0) return;
    const trimmedEmail = email.trim();
    if (!trimmedEmail) {
      setError('Please enter your registered email address.');
      return;
    }
    setOtpSending(true);
    setError('');
    setSuccessMessage('');
    try {
      if (!fullName) {
        await lookupAccount(trimmedEmail, userType);
      }
      await authService.sendOtp({ email: trimmedEmail, role: userType, purpose: 'PASSWORD_RESET', force: true });
      setOtpVerified(false); setOtpProof('');
      setOtpCountdown(120);
      setSuccessMessage(`A 4-digit OTP was sent to ${trimmedEmail}. It expires in 120 Seconds.`);
    } catch (err) {
      setError(err.message || 'Unable to send OTP.');
    } finally {
      setOtpSending(false);
    }
  };

  const verifyOtp = async () => {
    setError('');
    setSuccessMessage('');
    try {
      const verification = await authService.verifyOtp({ email: email.trim().toLowerCase(), otp: otp.trim(), role: userType, purpose: 'PASSWORD_RESET' });
      if (!verification?.otpProof) throw new Error('OTP proof is missing. Request a new code.');
      setOtpProof(verification.otpProof);
      setOtpVerified(true);
      setSuccessMessage('OTP verified successfully! You can now enter your new password.');
    } catch (err) {
      setError(err.message || 'Invalid OTP.');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError('');
    setSuccessMessage('');

    if (!otpVerified || !otpProof) {
      setError('Send and verify the OTP before saving your password.');
      setIsSubmitting(false);
      return;
    }

    const passwordRegex = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[!@#$%^&*(),.?":{}|<>]).{8,}$/;
    if (!passwordRegex.test(newPassword)) {
      setError('Password must be at least 8 characters long, contain at least one uppercase letter, one digit, and one special character.');
      setIsSubmitting(false);
      return;
    }

    if (newPassword !== confirmPassword) {
      setError('Passwords do not match. Please re-confirm your new password.');
      setIsSubmitting(false);
      return;
    }

    try {
      const requestPayload = {
        email: email.trim(),
        fullName,
        role: userType,
        newPassword,
        otpProof,
      };

      await authService.requestPasswordReset(requestPayload);

      setSuccessMessage('Password reset successfully! Redirecting to login...');
      setTimeout(() => {
        setIsSubmitting(false);
        navigate(userType === 'admin' ? '/Zyndex/Admin/Log-In.php' : '/Zyndex/User/Log-In.php', {
          replace: true,
          state: { signupSuccess: 'Your password has been reset successfully. Please log in with your new password.' }
        });
      }, 1500);

    } catch (err) {
      if (/otp|verification/i.test(err.message || '')) { setOtpVerified(false); setOtpProof(''); }
      setError(err.message || 'Failed to save password. Please try again.');
      setIsSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen relative overflow-hidden">
      {/* Maintenance Centered Modal */}
      {isMaintenanceActive && showMaintenanceModal && (
        <div className="fixed inset-0 z-[9999] flex items-center justify-center p-4 bg-slate-950/70 backdrop-blur-md">
          <motion.div
            initial={{ opacity: 0, scale: 0.95, y: 15 }}
            animate={{ opacity: 1, scale: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.95, y: 15 }}
            className="bg-white rounded-[28px] max-w-md w-full shadow-2xl border border-slate-200/80 overflow-hidden text-center relative"
          >
            <div className="bg-gradient-to-b from-[#e61919] via-[#f43f14] to-[#f95716] p-7 text-white text-center relative overflow-hidden">
              <button
                type="button"
                onClick={() => setShowMaintenanceModal(false)}
                className="absolute top-4 right-4 p-1.5 text-white/80 hover:text-white rounded-full bg-white/10 hover:bg-white/20 transition-all cursor-pointer"
                aria-label="Close dialog"
              >
                <X className="size-5" />
              </button>
              <div className="size-16 rounded-full bg-white/20 mx-auto flex items-center justify-center mb-3.5 shadow-inner ring-4 ring-white/10">
                <ShieldAlert className="size-8 text-white" />
              </div>
              <h3 className="text-2xl font-extrabold tracking-tight text-white">
                Platform Under Maintenance
              </h3>
              <p className="text-xs text-orange-100 font-semibold mt-1">
                Password Resets Suspended
              </p>
            </div>

            <div className="p-6 pt-5 space-y-4">
              <div className="p-4 bg-[#fffbeb] border border-[#fef3c7] rounded-2xl text-left flex items-start gap-3 shadow-xs">
                <AlertCircle className="size-5 text-[#d97706] shrink-0 mt-0.5" />
                <div className="text-xs text-[#92400e] leading-relaxed">
                  <p className="font-bold text-sm text-[#78350f] mb-1">
                    Maintenance Notice
                  </p>
                  <p>The Zyndex platform is currently undergoing scheduled maintenance. Password reset and verification services are temporarily suspended.</p>
                  <p className="mt-2 text-slate-600 font-medium">
                    Please try again once maintenance is concluded or contact our support team.
                  </p>
                </div>
              </div>

              <div className="pt-2 flex flex-col sm:flex-row items-center gap-3">
                <Link
                  to="/Zyndex/Contact/Contact-Us"
                  className="w-full py-3 px-5 rounded-2xl text-sm font-bold text-white bg-[#e50914] hover:bg-[#c70812] shadow-lg shadow-red-600/30 transition-all flex items-center justify-center gap-2 cursor-pointer"
                >
                  Contact Support
                </Link>
                <button
                  type="button"
                  onClick={() => setShowMaintenanceModal(false)}
                  className="w-full py-3 px-5 rounded-2xl text-sm font-bold text-slate-700 bg-slate-100 hover:bg-slate-200 transition-all cursor-pointer"
                >
                  Close Notice
                </button>
              </div>
            </div>
          </motion.div>
        </div>
      )}
      {/* Submission Loader */}
      <AnimatePresence>
        {showLoader && <SubmissionLoader message={loaderMessage} />}
      </AnimatePresence>

      {/* Animated Background */}
      <div className="absolute inset-0 bg-gradient-to-br from-orange-50 via-white to-amber-50">
        <div className="absolute inset-0 bg-grid-slate-100 [mask-image:linear-gradient(0deg,white,rgba(255,255,255,0.6))] bg-[size:32px_32px]" />
        
        {/* Floating Orbs */}
        <motion.div
          className="absolute top-20 left-20 w-72 h-72 bg-orange-400/20 rounded-full blur-3xl"
          animate={{
            x: [0, 100, 0],
            y: [0, -50, 0],
          }}
          transition={{
            duration: 20,
            repeat: Infinity,
            ease: "easeInOut"
          }}
        />
        <motion.div
          className="absolute bottom-20 right-20 w-96 h-96 bg-red-400/20 rounded-full blur-3xl"
          animate={{
            x: [0, -100, 0],
            y: [0, 50, 0],
          }}
          transition={{
            duration: 15,
            repeat: Infinity,
            ease: "easeInOut"
          }}
        />
      </div>

      {/* Header */}
      <motion.header 
        className="relative z-10 py-6 px-8 backdrop-blur-sm border-b border-orange-200/50 depth-3d-elevated glass-3d"
        initial={{ y: -100, opacity: 0 }}
        animate={{ y: 0, opacity: 1 }}
        transition={{ duration: 0.6, ease: [0.43, 0.13, 0.23, 0.96] }}
      >
        <div className="max-w-7xl mx-auto flex items-center justify-between">
          <motion.div 
            className="flex items-center gap-3"
            whileHover={{ scale: 1.05 }}
          >
            <div className="relative">
              <div className="absolute inset-0 bg-orange-600/20 rounded-xl blur-xl" />
              <div className="relative bg-gradient-to-br from-orange-600 to-red-600 p-2.5 rounded-xl shadow-lg">
                <BookOpen className="size-6 text-white" />
              </div>
            </div>
            <div>
              <h1 className="text-2xl font-bold bg-gradient-to-r from-orange-600 to-red-600 bg-clip-text text-transparent">
                Zyndex
              </h1>
              <p className="text-xs text-slate-500 font-medium">Educational Excellence</p>
            </div>
          </motion.div>

          {/* Back to Login Link */}
          <Link 
            to="/Zyndex/User/Log-In"
            className="px-4 py-2 text-sm font-medium text-slate-600 hover:text-orange-600 hover:bg-orange-50 rounded-lg transition-all"
          >
            Back to Login
          </Link>
        </div>
      </motion.header>

      {/* Main Content */}
      <div className="relative z-10 container mx-auto px-6 py-12">
        <div className="flex items-center justify-center min-h-[calc(100vh-200px)]">
          {/* Password Reset Form */}
          <motion.div
            initial={{ opacity: 0, y: 30 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.8, delay: 0.2, ease: [0.43, 0.13, 0.23, 0.96] }}
            className="relative w-full max-w-lg"
          >
            {/* Card Glow Effect */}
            <div className="absolute inset-0 bg-gradient-to-r from-orange-600 to-red-600 rounded-3xl blur-3xl opacity-10" />
            
            <div className="relative bg-white/80 backdrop-blur-xl rounded-3xl shadow-2xl border border-orange-200/50 p-8 lg:p-10 depth-3d-float glass-3d surface-highlight">
              {/* Title Section */}
              <motion.div
                initial={{ opacity: 0, y: -10 }}
                animate={{ opacity: 1, y: 0 }}
                transition={{ delay: 0.4 }}
                className="mb-8 text-center"
              >
                <div className="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-orange-500 to-red-600 rounded-2xl shadow-lg mb-4">
                  <KeyRound className="size-8 text-white" />
                </div>
                <h2 className="text-3xl font-bold text-slate-900 mb-2">
                  Reset Password
                </h2>
                <p className="text-slate-600">
                  Secure your account with a new password
                </p>
              </motion.div>

              {/* Form */}
              <motion.form
                onSubmit={handleSubmit}
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                transition={{ delay: 0.5 }}
                className="space-y-5"
              >
                {/* Error Message */}
                {error && (
                  <motion.div
                    initial={{ opacity: 0, y: -10 }}
                    animate={{ opacity: 1, y: 0 }}
                    className="p-4 bg-red-50 border border-red-200 rounded-xl"
                  >
                    <p className="text-sm text-red-600 font-medium">{error}</p>
                  </motion.div>
                )}

                {/* User Type Selection */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.5 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-3">
                    Account Type
                  </label>
                  <div className="relative p-1.5 bg-slate-100 rounded-xl depth-3d-input">
                    <div className="grid grid-cols-2 gap-1 relative">
                      {/* Sliding Background */}
                      <motion.div
                        className="absolute inset-y-0 w-1/2 bg-gradient-to-r from-orange-600 to-red-600 rounded-lg shadow-lg"
                        initial={false}
                        animate={{
                          x: userType === 'user' ? '0%' : '100%'
                        }}
                        transition={{
                          type: "spring",
                          stiffness: 300,
                          damping: 30
                        }}
                      />
                      
                      {/* User Button */}
                      <motion.button
                        type="button"
                        onClick={() => handleUserTypeChange('user')}
                        className={`relative z-10 py-3 px-6 rounded-lg font-semibold transition-colors ${
                          userType === 'user'
                            ? 'text-white'
                            : 'text-slate-600 hover:text-slate-900'
                        }`}
                        whileHover={{ scale: 1.02 }}
                        whileTap={{ scale: 0.98 }}
                      >
                        <div className="flex items-center justify-center gap-2">
                          <User className="size-4" />
                          <span>User</span>
                        </div>
                      </motion.button>

                      {/* Admin Button */}
                      <motion.button
                        type="button"
                        onClick={() => handleUserTypeChange('admin')}
                        className={`relative z-10 py-3 px-6 rounded-lg font-semibold transition-colors ${
                          userType === 'admin'
                            ? 'text-white'
                            : 'text-slate-600 hover:text-slate-900'
                        }`}
                        whileHover={{ scale: 1.02 }}
                        whileTap={{ scale: 0.98 }}
                      >
                        <div className="flex items-center justify-center gap-2">
                          <KeyRound className="size-4" />
                          <span>Admin</span>
                        </div>
                      </motion.button>
                    </div>
                  </div>
                </motion.div>

                {/* Full Name Field (Non-editable, auto-populated) */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.55 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-2">
                    Full Name
                  </label>
                  <div className="relative group">
                    <div className="relative flex items-center">
                      <User className="absolute left-4 size-5 text-slate-400 transition-colors" />
                      <input
                        type="text"
                        value={fullName}
                        readOnly
                        placeholder="Auto-filled once email is entered"
                        className="w-full pl-12 pr-4 py-3.5 bg-slate-100 border border-slate-200 text-slate-700 font-medium rounded-xl outline-none cursor-not-allowed select-none transition-all depth-3d-input"
                      />
                    </div>
                  </div>
                </motion.div>

                {/* Email Field */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.6 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-2">
                    Email ID
                    <span className="text-slate-500 font-normal ml-1">(Registered email)</span>
                  </label>
                  <div className="relative group">
                    <div className="absolute inset-0 bg-gradient-to-r from-orange-600 to-red-600 rounded-xl opacity-0 group-focus-within:opacity-10 blur transition-opacity" />
                    <div className="relative flex items-center">
                      <Mail className="absolute left-4 size-5 text-slate-400 group-focus-within:text-orange-600 transition-colors" />
                      <input
                        type="email"
                        value={email}
                        onChange={(e) => {
                          const val = e.target.value;
                          setEmail(val);
                          setError('');
                          setSuccessMessage('');
                          setOtpVerified(false); setOtpProof('');
                          if (val.trim()) {
                            lookupAccount(val, userType);
                          } else {
                            setFullName('');
                          }
                        }}
                        onBlur={() => lookupAccount(email, userType)}
                        placeholder="Enter your registered email"
                        pattern="[a-zA-Z0-9._%+\-]+@[a-zA-Z0-9.\-]+\.[a-zA-Z]{2,}"
                        title="Email must contain @ and a domain (e.g., .com, .org)"
                        className="w-full pl-12 pr-4 py-3.5 bg-slate-50 border border-orange-300/35 rounded-xl focus:bg-white focus:border-orange-400 focus:ring-4 focus:ring-orange-500/10 outline-none transition-all depth-3d-input"
                        required
                      />
                    </div>
                  </div>
                </motion.div>

                {/* OTP Verification */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.65 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-2">
                    OTP
                  </label>
                  <div className="flex gap-2">
                    <input
                      type="text"
                      inputMode="numeric"
                      maxLength="4"
                      value={otp}
                      onChange={(e) => { setOtp(e.target.value); setOtpVerified(false); setOtpProof(''); }}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          e.preventDefault();
                          if (otp && !otpVerified) {
                            verifyOtp();
                          }
                        }
                      }}
                      placeholder="4-digit code"
                      className="flex-1 px-4 py-3.5 bg-slate-50 border border-orange-300/35 rounded-xl outline-none"
                      required
                    />
                    <button
                      type="button"
                      onClick={sendOtp}
                      disabled={isMaintenanceActive || otpSending || !email || otpCountdown > 0}
                      className="px-4 py-3 bg-[#0b1f3a] text-white rounded-xl disabled:opacity-50 transition-all font-medium text-sm"
                    >
                      {otpSending ? 'Sending...' : isMaintenanceActive ? 'Maintenance' : otpCountdown > 0 ? `Resend (${otpCountdown}s)` : 'Send OTP'}
                    </button>
                    <button type="button" onClick={verifyOtp} disabled={!otp || otpVerified} className="px-4 py-3 bg-orange-600 text-white rounded-xl disabled:opacity-50">{otpVerified ? 'Verified' : 'Verify'}</button>
                  </div>
                </motion.div>

                {/* New Password Field */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.7 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-2">
                    New Password
                  </label>
                  <div className="relative group">
                    <div className="absolute inset-0 bg-gradient-to-r from-orange-600 to-red-600 rounded-xl opacity-0 group-focus-within:opacity-10 blur transition-opacity" />
                    <div className="relative flex items-center">
                      <Lock className="absolute left-4 size-5 text-slate-400 group-focus-within:text-orange-600 transition-colors z-10" />
                      <input
                        type={showNewPassword ? 'text' : 'password'}
                        value={newPassword}
                        onChange={(e) => setNewPassword(e.target.value)}
                        placeholder="Enter your new password"
                        className="w-full pl-12 pr-12 py-3.5 bg-slate-50 border border-orange-300/35 rounded-xl focus:bg-white focus:border-orange-400 focus:ring-4 focus:ring-orange-500/10 outline-none transition-all depth-3d-input"
                        required
                        minLength="8"
                      />
                      <motion.button
                        type="button"
                        onClick={() => setShowNewPassword(!showNewPassword)}
                        className="absolute right-4 p-1 text-slate-400 hover:text-orange-600 transition-colors z-10"
                        whileHover={{ scale: 1.1 }}
                        whileTap={{ scale: 0.95 }}
                      >
                        {showNewPassword ? <EyeOff className="size-5" /> : <Eye className="size-5" />}
                      </motion.button>
                    </div>
                  </div>
                  {newPassword && (
                    <motion.p 
                      initial={{ opacity: 0, height: 0 }}
                      animate={{ opacity: 1, height: 'auto' }}
                      className={`mt-1.5 text-xs font-medium ${passwordStrength.color}`}
                    >
                      Password strength: {passwordStrength.text}
                    </motion.p>
                  )}
                </motion.div>

                {/* Confirm New Password Field */}
                <motion.div
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.72 }}
                >
                  <label className="block text-sm font-semibold text-slate-700 mb-2">
                    Confirm New Password
                  </label>
                  <div className="relative group">
                    <div className="absolute inset-0 bg-gradient-to-r from-orange-600 to-red-600 rounded-xl opacity-0 group-focus-within:opacity-10 blur transition-opacity" />
                    <div className="relative flex items-center">
                      <Lock className="absolute left-4 size-5 text-slate-400 group-focus-within:text-orange-600 transition-colors z-10" />
                      <input
                        type={showConfirmPassword ? 'text' : 'password'}
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                        placeholder="Re-enter your new password to confirm"
                        className="w-full pl-12 pr-12 py-3.5 bg-slate-50 border border-orange-300/35 rounded-xl focus:bg-white focus:border-orange-400 focus:ring-4 focus:ring-orange-500/10 outline-none transition-all depth-3d-input"
                        required
                        minLength="8"
                      />
                      <motion.button
                        type="button"
                        onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                        className="absolute right-4 p-1 text-slate-400 hover:text-orange-600 transition-colors z-10"
                        whileHover={{ scale: 1.1 }}
                        whileTap={{ scale: 0.95 }}
                      >
                        {showConfirmPassword ? <EyeOff className="size-5" /> : <Eye className="size-5" />}
                      </motion.button>
                    </div>
                  </div>
                  {confirmPassword && newPassword !== confirmPassword && (
                    <motion.p
                      initial={{ opacity: 0, height: 0 }}
                      animate={{ opacity: 1, height: 'auto' }}
                      className="mt-1.5 text-xs font-medium text-red-500"
                    >
                      Passwords do not match.
                    </motion.p>
                  )}
                </motion.div>

                {/* Messages */}
                {successMessage && (
                  <motion.div
                    className="p-3.5 bg-emerald-50 border border-emerald-200 rounded-xl"
                    initial={{ opacity: 0, y: -10 }}
                    animate={{ opacity: 1, y: 0 }}
                  >
                    <p className="text-xs font-semibold text-emerald-800">{successMessage}</p>
                  </motion.div>
                )}

                {error && (
                  <motion.div
                    className="p-3.5 bg-red-50 border border-red-200 rounded-xl"
                    initial={{ opacity: 0, y: -10 }}
                    animate={{ opacity: 1, y: 0 }}
                  >
                    <p className="text-xs font-semibold text-red-700">{error}</p>
                  </motion.div>
                )}

                {/* Submit Button */}
                {isMaintenanceActive && (
                  <p className="text-xs text-amber-700 bg-amber-50 p-3 rounded-xl border border-amber-200 mt-4 text-center font-medium">
                    Platform is under scheduled maintenance. Password resets are temporarily disabled.
                  </p>
                )}
                <motion.button
                  type="submit"
                  disabled={isSubmitting || isMaintenanceActive}
                  className={`w-full relative group mt-8 ${isMaintenanceActive ? 'opacity-50 cursor-not-allowed' : ''}`}
                  whileHover={{ scale: isSubmitting || isMaintenanceActive ? 1 : 1.02 }}
                  whileTap={{ scale: isSubmitting || isMaintenanceActive ? 1 : 0.98 }}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: 0.75 }}
                >
                  <div className="absolute inset-0 bg-gradient-to-r from-orange-600 to-red-600 rounded-xl blur-xl opacity-50 group-hover:opacity-75 transition-opacity" />
                  <div className="relative flex items-center justify-center gap-2 py-4 px-6 bg-gradient-to-r from-orange-600 to-red-600 text-white font-semibold rounded-xl shadow-lg shadow-orange-600/30">
                    {isSubmitting ? (
                      <>
                        <motion.div
                          className="w-5 h-5 border-2 border-white border-t-transparent rounded-full"
                          animate={{ rotate: 360 }}
                          transition={{ duration: 1, repeat: Infinity, ease: "linear" }}
                        />
                        Saving...
                      </>
                    ) : (
                      <>
                        Save Password
                        <ArrowRight className="size-5 group-hover:translate-x-1 transition-transform" />
                      </>
                    )}
                  </div>
                </motion.button>
              </motion.form>
            </div>
          </motion.div>
        </div>
      </div>

      {/* Footer */}
      <footer className="relative z-10 border-t border-orange-200/50 backdrop-blur-sm mt-auto">
        <div className="container mx-auto px-6 py-8">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <p className="text-sm text-slate-600">
              © 2026 Zyndex • A ScholarSphere Digital Company • All rights reserved.
            </p>
            <div className="flex gap-6">
              <Link to="/Zyndex/Legal/Privacy" className="text-sm text-slate-600 hover:text-orange-600 transition-colors">
                Privacy
              </Link>
              <Link to="/Zyndex/Legal/Terms" className="text-sm text-slate-600 hover:text-orange-600 transition-colors">
                Terms
              </Link>
              <Link to="/Zyndex/Support/Frequently-Asked-Questions" className="text-sm text-slate-600 hover:text-orange-600 transition-colors">
                FAQ
              </Link>
            </div>
          </div>
        </div>
      </footer>
    </div>
  );
}
