/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        violet: {
          50: '#F5F3FF',   // Background (main app)
          100: '#EDE9FE',  // Sidebar text light / soft highlight
          200: '#DDD6FE',  // Card/surface border
          300: '#C4B5FD',
          400: '#A78BFA',  // Accent (badges, highlights, links)
          500: '#8B5CF6',
          600: '#7C3AED',  // Primary (buttons, active nav, headers)
          700: '#6D28D9',  // Primary hover
          800: '#5B21B6',
          900: '#4C1D95',  // Dark surface (sidebar)
          950: '#2E1065',
        },
        status: {
          success: '#22C55E',
          warning: '#F59E0B',
          danger: '#EF4444',
        }
      },
      boxShadow: {
        'soft': '0 4px 20px -2px rgba(124, 58, 237, 0.08), 0 2px 6px -1px rgba(0, 0, 0, 0.02)',
        'violet': '0 8px 25px -4px rgba(124, 58, 237, 0.25)',
      }
    },
  },
  plugins: [],
}
