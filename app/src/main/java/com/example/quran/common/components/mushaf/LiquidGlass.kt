 package com.example.quran.common.components.mushaf

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect

private const val MOST_PARTS = 32

/** A clear lens over the page: its rim bends what is under it and catches the light, and near parts melt together. */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
internal class LiquidGlass {
    private val shader = RuntimeShader(LIQUID_GLASS)

    fun effect(parts: List<Rect>, dp: Float, tint: Color, surface: Color, dark: Boolean, alpha: Float): RenderEffect {
        val shown = parts.widest().take(MOST_PARTS)
        val sides = FloatArray(MOST_PARTS * 4)
        shown.forEachIndexed { index, part ->
            sides[index * 4] = part.left - 4 * dp
            sides[index * 4 + 1] = part.top - 3 * dp
            sides[index * 4 + 2] = part.right + 4 * dp
            sides[index * 4 + 3] = part.bottom + 3 * dp
        }
        shader.setFloatUniform("parts", sides)
        shader.setIntUniform("count", shown.size)
        shader.setFloatUniform("dp", dp)
        shader.setFloatUniform("alpha", alpha)
        shader.setFloatUniform("dark", if (dark) 1f else 0f)
        shader.setFloatUniform("tint", tint.red, tint.green, tint.blue)
        shader.setFloatUniform("surface", surface.red, surface.green, surface.blue)
        return android.graphics.RenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }
}

/** The largest rectangles that fit in the lines together, so that the glass has no seams between its lines. */
internal fun List<Rect>.widest(): List<Rect> {
    val joined = indices.flatMap { first ->
        buildList {
            var part = this@widest[first]
            add(part)
            for (index in first + 1..this@widest.lastIndex) {
                val next = this@widest[index]
                if (next.top > this@widest[index - 1].bottom + 1f) break
                part = Rect(maxOf(part.left, next.left), minOf(part.top, next.top), minOf(part.right, next.right), maxOf(part.bottom, next.bottom))
                if (part.width <= 0f) break
                add(part)
            }
        }
    }.distinct()
    return joined.filter { part -> joined.none { it != part && it.left <= part.left && it.top <= part.top && it.right >= part.right && it.bottom >= part.bottom } }
}

private const val LIQUID_GLASS = """
uniform shader content;
uniform float4 parts[32];
uniform int count;
uniform float dp;
uniform float alpha;
uniform float dark;
uniform float3 tint;
uniform float3 surface;

// Distance to the edge, negative inside, and the direction out of the glass.
float3 rounded(float2 p, float4 part) {
    float2 center = (part.xy + part.zw) * 0.5;
    float2 extent = (part.zw - part.xy) * 0.5;
    float radius = min(15.0 * dp, min(extent.x, extent.y));
    float2 side = float2(p.x < center.x ? -1.0 : 1.0, p.y < center.y ? -1.0 : 1.0);
    float2 q = abs(p - center) - extent + radius;
    float corner = length(max(q, float2(0.0)));
    float2 away = q.x > q.y ? float2(1.0, 0.0) : float2(0.0, 1.0);
    if (corner > 0.0) away = max(q, float2(0.0)) / corner;
    return float3(corner + min(max(q.x, q.y), 0.0) - radius, away * side);
}

// Parts melt together, except where their edges run the same way.
float3 glass(float2 p) {
    float3 all = float3(100000.0, 0.0, 0.0);
    for (int i = 0; i < 32; i++) {
        if (i >= count) break;
        float3 part = rounded(p, parts[i]);
        float melt = max(11.0 * dp * (1.0 - dot(all.yz, part.yz)), 0.01);
        float h = clamp(0.5 + 0.5 * (all.x - part.x) / melt, 0.0, 1.0);
        all = float3(mix(all.x, part.x, h) - melt * h * (1.0 - h), mix(all.yz, part.yz, h));
    }
    return float3(all.x, all.yz / max(length(all.yz), 0.001));
}

half4 main(float2 p) {
    float4 page = float4(content.eval(p));
    float3 edge = glass(p);
    float d = edge.x;
    if (d > 16.0 * dp) return half4(page);
    float2 n = edge.yz;

    float shade = (1.0 - smoothstep(-2.0 * dp, 11.0 * dp, glass(p - float2(0.0, 3.0 * dp)).x)) * mix(0.20, 0.30, dark);
    float4 outside = page + (1.0 - page.a) * float4(tint * mix(0.55, 1.0, dark) * shade, shade);

    float t = clamp(1.0 + d / (8.0 * dp), 0.0, 1.0);
    float2 bend = n * t * t * t * 7.0 * dp;
    float4 r = float4(content.eval(p - bend * 1.07));
    float4 g = float4(content.eval(p - bend));
    float4 b = float4(content.eval(p - bend * 0.93));
    float3 body = mix(surface, tint, mix(0.05, 0.13, dark) + mix(0.20, 0.22, dark) * t * t);
    float3 color = float3(r.r, g.g, b.b) + body * (1.0 - float3(r.a, g.a, b.a));

    float light = dot(n, normalize(float2(-0.55, -0.85)));
    float shine = pow(max(light, 0.0), 1.5) + 0.75 * pow(max(-light, 0.0), 2.0);
    color = mix(color, float3(1.0), smoothstep(-7.0 * dp, 0.0, d) * shine * mix(0.55, 0.16, dark));
    color = mix(color, tint * mix(0.8, 1.0, dark), smoothstep(-dp, 0.0, d) * 0.6 * (1.0 - shine * 0.6));
    float rim = smoothstep(-2.4 * dp, -0.9 * dp, d) * (1.0 - smoothstep(-0.9 * dp, -0.2 * dp, d));
    color = mix(color, float3(1.0), rim * mix(0.35 + 0.65 * shine, 0.12 + 0.75 * shine, dark));

    float4 result = mix(outside, float4(color, 1.0), 1.0 - smoothstep(-0.6, 0.6, d));
    return half4(mix(page, result, alpha));
}
"""
