package dev.bouncyshot;

/**
 * Genie suck: an AGSL shader (Android 13+) in the spirit of the old iOS trash animation.
 *
 *  - the screen bends into an S-curve and its lower half pinches into a neck the width of the thumbnail
 *  - the content bunches up inside the neck, so the squeeze reads as depth
 *  - the top edge is pulled down through the neck, late, and lands with a small bounce
 *
 * Everything is a function of progress t. At t = 1 the shape is exactly the stock thumbnail, so the
 * effect is simply removed there.
 */
public final class Genie {
    private Genie() {}

    public static final String AGSL = "" +
            "uniform shader image;\n" +
            "uniform float2 res;\n" +      // view size in px
            "uniform float t;\n" +         // animation progress 0..1
            "uniform float amp;\n" +       // user strength multiplier
            "uniform float tl;\n" +        // target thumbnail rect (px)
            "uniform float tr;\n" +
            "uniform float tt;\n" +
            "uniform float tb;\n" +
            "uniform float r0;\n" +        // corner radius at the start / end (px)
            "uniform float rT;\n" +
            "\n" +
            "float sm(float x) { x = clamp(x, 0.0, 1.0); return x * x * (3.0 - 2.0 * x); }\n" +
            "\n" +
            "half4 main(float2 fc) {\n" +
            "  float W = res.x;\n" +
            "  float H = res.y;\n" +
            "  float mp = sm(t / 0.42);\n" +                                   // neck depth
            "  float bmp = sin(3.14159265 * clamp((t - 0.03) / 0.92, 0.0, 1.0));\n" +
            // fixed S-curve profile: wide up high, pinched from the thumbnail's top edge down
            "  float yN0 = 0.04 * H;\n" +
            "  float a = pow(sm((fc.y - yN0) / (tt - yN0)), 1.9);\n" +
            "  float wob = 0.03 * W * bmp * amp * sin(6.2831853 * (1.4 * fc.y / H - 1.6 * t)) * (1.0 - a);\n" +
            "  float xl = a * mp * tl + wob;\n" +
            "  float xr = W + (tr - W) * a * mp + wob;\n" +
            // the top edge is pulled down the neck, late and with a soft landing
            "  float g = clamp((t - 0.20) / 0.70, 0.0, 1.0);\n" +
            "  float gtop = g < 0.5 ? 4.0 * g * g * g : 1.0 - pow(-2.0 * g + 2.0, 3.0) / 2.0;\n" +
            "  float vb = clamp((t - 0.88) / 0.12, 0.0, 1.0);\n" +
            "  float yTop = tt * gtop + tt * 0.05 * sin(6.2831853 * vb) * (1.0 - vb);\n" +
            "  float yBot = mix(H, tb, mp);\n" +
            "  float hS = max(yBot - yTop, 1.0);\n" +
            "  float s = (fc.y - yTop) / hS;\n" +
            "  float kappa = 1.0 + 0.9 * amp * bmp;\n" +                      // content bunches up near the neck
            "  float v0 = 1.0 - pow(1.0 - clamp(s, 0.0, 1.0), kappa);\n" +
            "  float wS = max(xr - xl, 1.0);\n" +
            "  float u0 = (fc.x - xl) / wS;\n" +
            // rounded-rect mask of the deformed shape
            "  float px = (u0 - 0.5) * wS;\n" +
            "  float py = (s - 0.5) * hS;\n" +
            "  float rr = mix(r0, rT, mp);\n" +
            "  float2 q = float2(abs(px) - (wS * 0.5 - rr), abs(py) - (hS * 0.5 - rr));\n" +
            "  float sdf = length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - rr;\n" +
            "  float mask = clamp(0.5 - sdf, 0.0, 1.0);\n" +
            "  if (mask <= 0.0) return half4(0.0);\n" +
            "  float3 col = image.eval(float2(clamp(u0, 0.0, 1.0) * W, v0 * H)).rgb;\n" +
            // squeezed parts get a little darker so the warp reads as depth; quick flash at the start
            "  float cw = clamp(wS / W, 0.0, 1.0);\n" +
            "  col = col * (1.0 - 0.30 * amp * (1.0 - cw) * bmp);\n" +
            "  float fl = 0.40 * exp(-t / 0.04);\n" +
            "  col = mix(col, float3(1.0), fl);\n" +
            "  return half4(half3(col * mask), half(mask));\n" +
            "}\n";
}
