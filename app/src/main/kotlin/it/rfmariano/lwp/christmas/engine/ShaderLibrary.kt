package it.rfmariano.lwp.christmas.engine

import android.opengl.GLES20
import android.util.Log

class ShaderProgram(
    val programId: Int,
) {
    private val uniformCache = HashMap<String, Int>()
    private val attribCache = HashMap<String, Int>()

    fun use() {
        GLES20.glUseProgram(programId)
    }

    fun uniform(name: String): Int =
        uniformCache.getOrPut(name) { GLES20.glGetUniformLocation(programId, name) }

    fun attrib(name: String): Int =
        attribCache.getOrPut(name) { GLES20.glGetAttribLocation(programId, name) }

    fun release() {
        if (programId != 0) {
            GLES20.glDeleteProgram(programId)
        }
    }
}

class ShaderLibrary {
    val sparkle: ShaderProgram
    val sparkleRainbow: ShaderProgram
    val constantParticle: ShaderProgram
    val snow: ShaderProgram
    val superSnow: ShaderProgram
    val spotlightSmooth: ShaderProgram
    val spotlightFlare: ShaderProgram
    val sky: ShaderProgram
    val fireworks: ShaderProgram
    val lantern: ShaderProgram
    val reindeer: ShaderProgram
    val trail: ShaderProgram
    val textQuad: ShaderProgram

    private val allPrograms: List<ShaderProgram>

    init {
        sparkle = compile(SPARKLE_VERT, SPARKLE_FRAG, "sparkle")
        sparkleRainbow = compile(SPARKLE_RAINBOW_VERT, SPARKLE_FRAG, "sparkleRainbow")
        constantParticle = compile(CONSTANT_PARTICLE_VERT, CONSTANT_PARTICLE_FRAG, "constantParticle")
        snow = compile(SNOW_VERT, SNOW_FRAG, "snow")
        superSnow = compile(SUPER_SNOW_VERT, SNOW_FRAG, "superSnow")
        spotlightSmooth = compile(SPOTLIGHT_SMOOTH_VERT, SPOTLIGHT_SMOOTH_FRAG, "spotlightSmooth")
        spotlightFlare = compile(SPOTLIGHT_FLARE_VERT, SPOTLIGHT_FLARE_FRAG, "spotlightFlare")
        sky = compile(SKY_VERT, SKY_FRAG, "sky")
        fireworks = compile(FIREWORKS_VERT, SNOW_FRAG, "fireworks")
        lantern = compile(LANTERN_VERT, TEXTURED_FRAG, "lantern")
        reindeer = compile(REINDEER_VERT, SPARKLE_FRAG, "reindeer")
        trail = compile(TRAIL_VERT, SPARKLE_FRAG, "trail")
        textQuad = compile(TEXT_QUAD_VERT, TEXTURED_FRAG, "textQuad")

        allPrograms = listOf(
            sparkle,
            sparkleRainbow,
            constantParticle,
            snow,
            superSnow,
            spotlightSmooth,
            spotlightFlare,
            sky,
            fireworks,
            lantern,
            reindeer,
            trail,
            textQuad,
        )
    }

    fun release() {
        allPrograms.forEach { it.release() }
    }

    private fun compile(vertSrc: String, fragSrc: String, label: String): ShaderProgram {
        val vs = compileStage(GLES20.GL_VERTEX_SHADER, vertSrc, "$label.vert")
        val fs = compileStage(GLES20.GL_FRAGMENT_SHADER, fragSrc, "$label.frag")
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)

        val status = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetProgramInfoLog(program)
            Log.e(TAG, "Failed to link shader $label: $log")
            GLES20.glDeleteProgram(program)
            throw IllegalStateException("Shader link error ($label): $log")
        }
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)
        return ShaderProgram(program)
    }

    private fun compileStage(type: Int, src: String, label: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val status = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES20.glGetShaderInfoLog(shader)
            Log.e(TAG, "Failed to compile shader $label: $log")
            GLES20.glDeleteShader(shader)
            throw IllegalStateException("Shader compile error ($label): $log")
        }
        return shader
    }

    companion object {
        private const val TAG = "ShaderLibrary"

        private const val SPARKLE_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform vec4 uColor1;
            uniform vec4 uColor2;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixExtra;

            varying vec2 vTex;
            varying vec4 vColor;

            void main() {
                float phaseOffset = aPosPhase.w;
                float twinkle = 0.28 + 0.72 * abs(sin(uPhase + phaseOffset));
                float brightness = 0.55 + 0.65 * twinkle;
                float s = twinkle * uSizeScale;
                vec4 clipPos = uMvp * vec4(aPosPhase.xyz, 1.0);
                float dx = aOffsetUv.x * s * uAspectInv;
                float dy = aOffsetUv.y * s;
                vTex = aOffsetUv.zw;
                vColor = mix(uColor1, uColor2, aMixExtra.x) * brightness;
                vColor.a = uColor1.a;
                gl_Position = vec4(clipPos.x + dx, clipPos.y + dy, clipPos.z, clipPos.w);
            }
        """

        private const val SPARKLE_RAINBOW_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform vec4 uColor1;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixExtra;

            varying vec2 vTex;
            varying vec4 vColor;

            void main() {
                float phaseOffset = aPosPhase.w;
                float twinkle = 0.30 + 0.70 * abs(sin(uPhase + phaseOffset));
                float brightness = 0.65 + 0.65 * twinkle;
                float s = twinkle * uSizeScale;
                vec4 clipPos = uMvp * vec4(aPosPhase.xyz, 1.0);
                float dx = aOffsetUv.x * s * uAspectInv;
                float dy = aOffsetUv.y * s;
                vTex = aOffsetUv.zw;
                float cm = aMixExtra.x + uPhase * 0.08;
                vec3 r1 = mix(vec3(1.0, 0.15, 0.10), vec3(0.10, 1.0, 0.30), 0.5 + 0.5 * sin(cm * 3.14159));
                vec3 r2 = mix(r1, vec3(0.15, 0.45, 1.0), 0.5 + 0.5 * sin(cm * 4.7 + 1.2));
                vColor = vec4(r2 * brightness * uColor1.a, uColor1.a);
                gl_Position = vec4(clipPos.x + dx, clipPos.y + dy, clipPos.z, clipPos.w);
            }
        """

        private const val SPARKLE_FRAG = """
            precision mediump float;
            uniform sampler2D uSampler;
            varying vec2 vTex;
            varying vec4 vColor;

            void main() {
                gl_FragColor = texture2D(uSampler, vTex) * vColor;
            }
        """

        private const val CONSTANT_PARTICLE_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform vec4 uColor;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;

            varying vec2 vTex;

            void main() {
                vec4 clipPos = uMvp * vec4(aPosPhase.xyz, 1.0);
                float dx = aOffsetUv.x * uSizeScale * uAspectInv;
                float dy = aOffsetUv.y * uSizeScale;
                vTex = aOffsetUv.zw;
                gl_Position = vec4(clipPos.x + dx, clipPos.y + dy, clipPos.z, clipPos.w);
            }
        """

        private const val CONSTANT_PARTICLE_FRAG = """
            precision mediump float;
            uniform sampler2D uSampler;
            uniform vec4 uColor;
            varying vec2 vTex;

            void main() {
                gl_FragColor = texture2D(uSampler, vTex) * uColor;
            }
        """

        private const val SNOW_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform float uAspectInv;
            uniform float uSizeScale;
            uniform float uFallHeight;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixExtra;

            varying vec2 vTex;

            void main() {
                float p1 = aPosPhase.w;
                float p2 = aMixExtra.x;
                float twinkle = 0.50 + 0.50 * abs(sin(uPhase * 3.1 + p1));
                float cycle = max(uFallHeight + 1.2, 1.2);
                float fallCycle = max(0.0, uFallHeight - mod(uPhase * 0.55 + p2 * cycle, cycle));
                vec3 pos = aPosPhase.xyz;
                pos.y += fallCycle;
                pos.x += fallCycle * sin(uPhase * 1.4 + p1) * 0.055;
                pos.z += fallCycle * cos(uPhase * 1.7 + p2 * 6.2831853) * 0.055;
                vec4 clipPos = uMvp * vec4(pos, 1.0);
                float s = twinkle * uSizeScale;
                vTex = aOffsetUv.zw;
                gl_Position = vec4(
                    clipPos.x + aOffsetUv.x * s * uAspectInv,
                    clipPos.y + aOffsetUv.y * s,
                    clipPos.z,
                    clipPos.w
                );
            }
        """

        private const val SUPER_SNOW_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform float uFlutter;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixExtra;

            varying vec2 vTex;

            void main() {
                float p1 = aPosPhase.w;
                float p2 = aMixExtra.x;
                float fallNorm = mod(uPhase * 0.52 + p2, 5.6);
                vec3 pos = aPosPhase.xyz;
                pos.y += (2.8 - fallNorm) * 1.6;
                pos.x += (sin(uPhase * 2.4 + p1) * 0.14 + cos(uPhase * 3.1 + p2) * 0.08) * uFlutter;
                pos.z += (cos(uPhase * 2.7 + p2) * 0.14 + sin(uPhase * 2.1 + p1) * 0.08) * uFlutter;
                vec4 clipPos = uMvp * vec4(pos, 1.0);
                vTex = aOffsetUv.zw;
                gl_Position = vec4(
                    clipPos.x + aOffsetUv.x * uSizeScale * uAspectInv,
                    clipPos.y + aOffsetUv.y * uSizeScale,
                    clipPos.z,
                    clipPos.w
                );
            }
        """

        private const val SNOW_FRAG = """
            precision mediump float;
            uniform sampler2D uSampler;
            uniform vec4 uColor;
            varying vec2 vTex;

            void main() {
                gl_FragColor = texture2D(uSampler, vTex) * uColor;
            }
        """

        private const val SPOTLIGHT_SMOOTH_VERT = """
            precision mediump float;
            attribute vec2 aPos;
            attribute vec2 aUv;
            varying vec2 vUv;
            void main() {
                vUv = aUv;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """

        private const val SPOTLIGHT_SMOOTH_FRAG = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec4 uBgColor;
            uniform vec2 uLightPos;
            uniform float uBrightness;
            uniform float uSoftGlow;
            uniform float uAspect;
            uniform highp float uPhase;
            varying vec2 vUv;

            void main() {
                float safeAspect = max(uAspect, 0.1);
                float sx = sqrt(safeAspect);
                vec2 aspectScale = vec2(sx, 1.0 / sx);
                vec2 d = (vUv - uLightPos) * aspectScale;
                float dist = length(d * vec2(1.0, 0.72));
                float cone = exp(-dist * dist * (uSoftGlow > 0.5 ? 2.2 : 3.6));
                float caustic = 1.0;
                if (uSoftGlow > 0.5) {
                    vec2 cUv = (vUv - 0.5) * aspectScale + 0.5;
                    float wave1 = sin(cUv.x * 8.0 + uPhase * 0.7) * cos(cUv.y * 5.0 - uPhase * 0.5);
                    float wave2 = sin((cUv.x + cUv.y) * 6.5 - uPhase * 0.9);
                    caustic = 0.78 + 0.22 * (wave1 * 0.6 + wave2 * 0.4);
                }
                float floorX = (vUv.x - 0.5) * 2.1 * max(safeAspect / 0.5625, 1.0);
                float floorGlow = exp(-pow((vUv.y - 0.10) * 4.5, 2.0)) * exp(-pow(floorX, 2.0)) * 0.42;
                vec3 rgb = uBgColor.rgb + uColor.rgb * (cone * caustic * 0.95 + floorGlow) * uBrightness;
                gl_FragColor = vec4(rgb, 1.0);
            }
        """

        private const val SPOTLIGHT_FLARE_VERT = """
            precision mediump float;
            attribute vec2 aPos;
            attribute vec2 aUv;
            varying vec2 vUv;
            void main() {
                vUv = aUv;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """

        private const val SPOTLIGHT_FLARE_FRAG = """
            precision mediump float;
            uniform sampler2D uSampler;
            uniform vec4 uColor;
            uniform vec4 uBgColor;
            uniform vec2 uLightPos;
            uniform float uBrightness;
            uniform float uAspect;
            uniform highp float uPhase;
            varying vec2 vUv;

            void main() {
                float safeAspect = max(uAspect, 0.1);
                float sx = sqrt(safeAspect);
                vec2 aspectScale = vec2(sx, 1.0 / sx);
                vec2 d = (vUv - uLightPos) * aspectScale;
                float dist = length(d);
                float angle = atan(d.y, d.x);
                float uRay = fract(angle / 6.2831853 + uPhase * 0.015);
                float raySample = texture2D(uSampler, vec2(uRay, clamp(dist * 0.85, 0.02, 0.98))).r;
                float core = exp(-dist * dist * 16.0);
                float halo = exp(-dist * 2.1) * (0.45 + 0.75 * raySample);
                float floorX = (vUv.x - 0.5) * 2.0 * max(safeAspect / 0.5625, 1.0);
                float floorGlow = exp(-pow((vUv.y - 0.10) * 4.5, 2.0)) * exp(-pow(floorX, 2.0)) * 0.45;
                vec3 rgb = uBgColor.rgb
                    + uColor.rgb * (halo * 0.95 + floorGlow) * uBrightness
                    + mix(uColor.rgb, vec3(1.0, 0.97, 0.88), 0.72) * core * 1.15 * uBrightness;
                gl_FragColor = vec4(rgb, 1.0);
            }
        """

        private const val SKY_VERT = """
            precision mediump float;
            attribute vec2 aPos;
            attribute vec2 aUv;
            varying vec2 vUv;
            void main() {
                vUv = aUv;
                gl_Position = vec4(aPos, 0.999, 1.0);
            }
        """

        private const val SKY_FRAG = """
            precision mediump float;
            uniform vec4 uTopColor;
            uniform vec4 uBottomColor;
            uniform float uAlpha;
            varying vec2 vUv;
            void main() {
                vec3 col = mix(uBottomColor.rgb, uTopColor.rgb, clamp(vUv.y, 0.0, 1.0));
                gl_FragColor = vec4(col * uAlpha, uAlpha);
            }
        """

        private const val FIREWORKS_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform float uRadius;
            uniform float uDroop;
            uniform float uParticleSize;
            uniform float uAspectInv;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixExtra;

            varying vec2 vTex;

            void main() {
                float pOffset = aPosPhase.w;
                float twinkle = 0.35 + 0.65 * abs(sin(uPhase * 7.5 + pOffset));
                float s = uParticleSize * twinkle * aMixExtra.y;
                vec3 posM = aPosPhase.xyz * (uRadius * aMixExtra.x);
                posM.y -= uDroop * aMixExtra.x;
                vec4 clipPos = uMvp * vec4(posM, 1.0);
                vTex = aOffsetUv.zw;
                gl_Position = vec4(
                    clipPos.x + aOffsetUv.x * s * uAspectInv,
                    clipPos.y + aOffsetUv.y * s,
                    clipPos.z,
                    clipPos.w
                );
            }
        """

        private const val LANTERN_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform vec2 uTexOffset;
            attribute vec3 aPos;
            attribute vec2 aUv;
            varying vec2 vTex;
            void main() {
                vTex = aUv * 0.5 + uTexOffset;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val TEXT_QUAD_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            attribute vec3 aPos;
            attribute vec2 aUv;
            varying vec2 vTex;
            void main() {
                vTex = aUv;
                gl_Position = uMvp * vec4(aPos, 1.0);
            }
        """

        private const val TEXTURED_FRAG = """
            precision mediump float;
            uniform sampler2D uSampler;
            uniform vec4 uColor;
            varying vec2 vTex;
            void main() {
                gl_FragColor = texture2D(uSampler, vTex) * uColor;
            }
        """

        private const val REINDEER_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform float uInterp;
            uniform vec4 uColor1;
            uniform vec4 uColor2;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPair;
            attribute vec4 aOffsetUv;
            attribute vec2 aMixPhase;

            varying vec2 vTex;
            varying vec4 vColor;

            void main() {
                float pOffset = aMixPhase.y;
                float twinkle = 0.45 + 0.55 * abs(sin(uPhase * 2.6 + pOffset));
                vec2 p = mix(aPosPair.xy, aPosPair.zw, uInterp);
                vec4 clipPos = uMvp * vec4(p, 0.0, 1.0);
                float s = twinkle * uSizeScale;
                vTex = aOffsetUv.zw;
                vColor = mix(uColor1, uColor2, aMixPhase.x) * (0.65 + 0.55 * twinkle);
                vColor.a = uColor1.a;
                gl_Position = vec4(
                    clipPos.x + aOffsetUv.x * s * uAspectInv,
                    clipPos.y + aOffsetUv.y * s,
                    clipPos.z,
                    clipPos.w
                );
            }
        """

        private const val TRAIL_VERT = """
            precision mediump float;
            uniform mat4 uMvp;
            uniform highp float uPhase;
            uniform float uPhaseCycle;
            uniform vec4 uTrailPos;
            uniform vec4 uColor1;
            uniform vec4 uColor2;
            uniform float uAspectInv;
            uniform float uSizeScale;

            attribute vec4 aPosPhase;
            attribute vec4 aOffsetUv;

            varying vec2 vTex;
            varying vec4 vColor;

            void main() {
                float t = fract(aPosPhase.w + uPhaseCycle);
                vec2 pos = mix(uTrailPos.xy, uTrailPos.zw, t) + aPosPhase.xy * (0.25 + t * 0.9);
                vec4 clipPos = uMvp * vec4(pos, 0.0, 1.0);
                float twinkle = 0.4 + 0.6 * abs(sin(uPhase * 3.5 + aPosPhase.z));
                float fade = sin(t * 3.14159265);
                float s = twinkle * fade * uSizeScale;
                vTex = aOffsetUv.zw;
                vColor = mix(uColor1, uColor2, t) * (fade * 1.1);
                vColor.a = uColor1.a * fade;
                gl_Position = vec4(
                    clipPos.x + aOffsetUv.x * s * uAspectInv,
                    clipPos.y + aOffsetUv.y * s,
                    clipPos.z,
                    clipPos.w
                );
            }
        """
    }
}
