/** Tema visual compartilhado: cores e famílias tipográficas do Maestro. */
import type { Config } from 'tailwindcss';

export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        maestro: {
          navy: '#002C2B',
          orange: '#FF3D00',
          teal: '#076461',
          tealLight: '#0A837F',
          yellow: '#FFBC11',
        },
      },
      fontFamily: {
        poppins: ['Poppins', 'sans-serif'],
        inter: ['Inter', 'sans-serif'],
      },
    },
  },
  plugins: [],
} satisfies Config;