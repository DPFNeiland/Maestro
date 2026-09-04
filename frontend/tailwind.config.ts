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
// o tailwind é um framework CSS que permite criar interfaces de usuário de forma rápida e eficiente, utilizando classes utilitárias pré-definidas.
// no arquivo tailwind.config.ts, você pode personalizar as cores, fontes e outros aspectos do framework para atender às necessidades do seu projeto.