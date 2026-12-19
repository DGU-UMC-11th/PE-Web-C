import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";
import nextTypescript from "eslint-config-next/typescript";

export default defineConfig([
  ...nextVitals,
  ...nextTypescript,
  {
    // Preserve the existing poster, backdrop, and icon loading behavior.
    rules: { "@next/next/no-img-element": "off" },
  },
  globalIgnores([".next/**", "next-env.d.ts"]),
]);
