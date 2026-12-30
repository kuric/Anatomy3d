package com.example.gl

import android.opengl.GLES20

object AnatomyShaders {

    // Full-screen radial studio obsidian backdrop shader (strict GLSL ES 1.00)
    const val BG_VERTEX_SHADER = """
        attribute vec2 aPosition;
        varying vec2 vUv;
        void main() {
            vUv = aPosition * 0.5 + 0.5;
            gl_Position = vec4(aPosition, 0.999, 1.0);
        }
    """

    const val BG_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec2 vUv;
        uniform float uIsCellMode;
        uniform float uIsLightTheme;
        void main() {
            vec2 centered = (vUv - vec2(0.5, 0.52)) * vec2(1.12, 0.90);
            float dist = length(centered);
            float glow = 1.0 - smoothstep(0.0, 0.94, dist);
            float lowerShade = smoothstep(0.0, 0.30, vUv.y);

            vec3 darkEdge = vec3(0.028, 0.045, 0.075);
            vec3 darkBody = vec3(0.088, 0.148, 0.228);
            vec3 darkCell = vec3(0.055, 0.160, 0.210);
            vec3 darkCol = mix(darkEdge, mix(darkBody, darkCell, uIsCellMode), glow * 0.88);
            darkCol *= (0.85 + 0.15 * lowerShade);

            vec3 lightEdge = vec3(0.67, 0.74, 0.83);
            vec3 lightBody = vec3(0.84, 0.89, 0.94);
            vec3 lightCell = vec3(0.76, 0.88, 0.90);
            vec3 lightCol = mix(lightEdge, mix(lightBody, lightCell, uIsCellMode), glow * 0.92);
            lightCol *= (0.94 + 0.06 * lowerShade);

            vec3 col = mix(darkCol, lightCol, uIsLightTheme);
            gl_FragColor = vec4(col, 1.0);
        }
    """

    // Main anatomical shader with procedural 3D surface micro-grain for real bone, muscle, organ, connective & cell realism
    const val MESH_VERTEX_SHADER = """
        uniform mat4 uMvpMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vWorldPos;
        varying vec3 vLocalPos;
        varying vec3 vWorldNormal;
        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vLocalPos = aPosition;
            vWorldNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
            gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
        }
    """

    const val MESH_FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec4 uBaseColor;
        uniform vec3 uCameraPos;
        uniform vec3 uHighlightColor;
        uniform float uHighlightStrength;
        uniform float uShininess;
        uniform float uSpecularStrength;
        uniform float uRimStrength;
        uniform float uAlphaOverride;
        uniform float uDimFactor;
        // 0 = BONE, 1 = MUSCLE, 2 = CONNECTIVE, 3 = ORGAN, 4 = CELL
        uniform float uMaterialType;
        varying vec3 vWorldPos;
        varying vec3 vLocalPos;
        varying vec3 vWorldNormal;

        float hash31(vec3 p) {
            return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453123);
        }

        float valueNoise(vec3 p) {
            vec3 i = floor(p);
            vec3 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float n000 = hash31(i);
            float n100 = hash31(i + vec3(1.0, 0.0, 0.0));
            float n010 = hash31(i + vec3(0.0, 1.0, 0.0));
            float n110 = hash31(i + vec3(1.0, 1.0, 0.0));
            float n001 = hash31(i + vec3(0.0, 0.0, 1.0));
            float n101 = hash31(i + vec3(1.0, 0.0, 1.0));
            float n011 = hash31(i + vec3(0.0, 1.0, 1.0));
            float n111 = hash31(i + vec3(1.0, 1.0, 1.0));
            float nx00 = mix(n000, n100, f.x);
            float nx10 = mix(n010, n110, f.x);
            float nx01 = mix(n001, n101, f.x);
            float nx11 = mix(n011, n111, f.x);
            float nxy0 = mix(nx00, nx10, f.y);
            float nxy1 = mix(nx01, nx11, f.y);
            return mix(nxy0, nxy1, f.z);
        }

        void main() {
            vec3 N = normalize(vWorldNormal);
            vec3 V = normalize(uCameraPos - vWorldPos);

            // Studio 3-point lighting with warm museum key light
            vec3 Lkey = normalize(vec3(0.52, 0.72, 0.78));
            vec3 Lfill = normalize(vec3(-0.78, 0.28, 0.45));
            vec3 Lback = normalize(vec3(-0.12, 0.42, -0.92));

            float diffKey = max(dot(N, Lkey), 0.0);
            float diffFill = max(dot(N, Lfill), 0.0);
            float diffBack = max(dot(N, Lback), 0.0);

            // Procedural organic micro-texture per anatomical tissue type
            vec3 base = uBaseColor.rgb;
            float specMod = 1.0;

            if (uMaterialType < 0.5) {
                // REAL MUSEUM CORTICAL BONE: crisp ivory highlights + rich warm amber-ochre curvature shading
                float coarse = valueNoise(vLocalPos * 28.0);
                float fine = valueNoise(vLocalPos * 78.0);
                float haversian = sin(vLocalPos.x * 125.0 + vLocalPos.z * 96.0 + coarse * 3.0) * 0.5 + 0.5;
                float boneTone = 0.84 + coarse * 0.16 + fine * 0.08 + haversian * 0.05;
                // Deeper amber-ochre shading proportional to bone luminance (preserves dark skull cavities)
                float lum = dot(base, vec3(0.30, 0.59, 0.11));
                float isCavity = 1.0 - smoothstep(0.14, 0.34, lum);
                vec3 warmOchre = base * vec3(0.68, 0.49, 0.30);
                float shadeFactor = clamp(diffKey * 0.92 + 0.16, 0.0, 1.0);
                vec3 cortical = mix(warmOchre, base * boneTone, 0.34 + 0.66 * shadeFactor);
                base = mix(cortical, base * 0.92, isCavity);
                // Subtle micro-pores & edge contour definition
                if (fine < 0.19 && isCavity < 0.5) {
                    base *= 0.87;
                }
                float edgeAo = smoothstep(0.0, 0.35, max(dot(N, V), 0.0));
                base *= mix(0.76, 1.0, edgeAo * (1.0 - isCavity) + isCavity);
                specMod = 0.85 + 0.40 * coarse;
            } else if (uMaterialType < 1.5) {
                // STRIATED SKELETAL MUSCLE: parallel fiber bundles & fascia sheen
                float coarse = valueNoise(vLocalPos * 20.0);
                float fibers = sin(vLocalPos.x * 110.0 + vLocalPos.z * 48.0 + coarse * 2.5) * 0.5 + 0.5;
                float crossBand = sin(vLocalPos.y * 55.0 + coarse * 4.0) * 0.5 + 0.5;
                vec3 deepFiber = base * vec3(0.68, 0.55, 0.58);
                base = mix(deepFiber, base * 1.14, fibers * 0.72 + crossBand * 0.18);
                specMod = 0.8 + 0.4 * fibers;
            } else if (uMaterialType < 2.5) {
                // CONNECTIVE TISSUE (cartilage, ligaments, tendons): glistening woven collagen bundles
                float weaveA = sin(vLocalPos.y * 130.0 + vLocalPos.x * 40.0) * 0.5 + 0.5;
                float weaveB = sin(vLocalPos.x * 120.0 - vLocalPos.z * 60.0) * 0.5 + 0.5;
                float sheen = valueNoise(vLocalPos * 32.0);
                vec3 pearl = vec3(0.88, 0.95, 1.0);
                base = mix(base * 0.86, pearl, 0.25 * (weaveA * weaveB) + 0.16 * sheen);
                specMod = 1.25 + 0.35 * weaveA;
            } else if (uMaterialType < 3.5) {
                // VISCERAL INTERNAL ORGAN: moist lobular parenchymal micro-detail
                float lobule = valueNoise(vLocalPos * 38.0);
                float micro = valueNoise(vLocalPos * 85.0);
                base *= (0.88 + 0.16 * lobule + 0.06 * micro);
                specMod = 1.05 + 0.25 * lobule;
            } else {
                // REALISTIC CELL & ORGANELLES: crisp cytoplasmic depth & organic shimmer
                float bio = valueNoise(vLocalPos * 16.0);
                float speck = valueNoise(vLocalPos * 42.0);
                base *= (0.90 + 0.16 * bio + 0.06 * speck);
                specMod = 1.15;
            }

            base *= uDimFactor;

            // Subsurface-inspired warm wrap diffuse for realistic biological depth
            float wrapKey = max((dot(N, Lkey) + 0.22) / 1.22, 0.0);
            float wrapFill = max((dot(N, Lfill) + 0.18) / 1.18, 0.0);

            vec3 Hkey = normalize(Lkey + V);
            float spec = pow(max(dot(N, Hkey), 0.0), uShininess) * uSpecularStrength * specMod;

            // Subtle Fresnel rim light for studio separation
            float fresnel = pow(1.0 - max(dot(N, V), 0.0), 2.7);

            vec3 ambient = base * vec3(0.24, 0.26, 0.30);
            vec3 keyCol = base * vec3(1.06, 1.02, 0.95) * wrapKey * 0.82;
            vec3 fillCol = base * vec3(0.64, 0.78, 0.98) * wrapFill * 0.36;
            vec3 backCol = base * vec3(0.76, 0.90, 1.04) * diffBack * 0.28;
            vec3 specCol = vec3(1.0, 0.98, 0.95) * spec;
            vec3 rimBase = (uMaterialType < 0.5) ? vec3(0.86, 0.84, 0.78) : vec3(0.58, 0.84, 0.98);
            vec3 rimCol = mix(rimBase, uHighlightColor, clamp(uHighlightStrength, 0.0, 1.0)) * fresnel * uRimStrength;

            vec3 color = ambient + keyCol + fillCol + backCol + specCol + rimCol;

            // Highlight / selection pulse overlay
            color = mix(color, color * 0.62 + uHighlightColor * 0.58 + uHighlightColor * fresnel * 0.62, uHighlightStrength);

            float alpha = clamp(uBaseColor.a * uAlphaOverride, 0.0, 1.0);
            if (uHighlightStrength > 0.25) {
                alpha = max(alpha, 0.88);
            }
            gl_FragColor = vec4(color, alpha);
        }
    """

    fun linkProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vShader)
        GLES20.glAttachShader(program, fShader)
        GLES20.glLinkProgram(program)
        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(program)
            GLES20.glDeleteProgram(program)
            throw RuntimeException("OpenGL shader link failed: $log")
        }
        GLES20.glDeleteShader(vShader)
        GLES20.glDeleteShader(fShader)
        return program
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(shader)
            GLES20.glDeleteShader(shader)
            throw RuntimeException("OpenGL shader compile failed: $log")
        }
        return shader
    }
}
