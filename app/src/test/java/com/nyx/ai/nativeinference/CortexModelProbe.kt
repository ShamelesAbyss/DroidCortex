package com.nyx.ai.nativeinference

import com.nyx.ai.performance.CortexCognition
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/** Real-model host evidence only; never a mocked Android benchmark. */
object CortexModelProbe {
    @JvmStatic fun main(args: Array<String>) {
        require(args.size == 4) { "model report sourceSha expectedModelSha" }
        val model = File(args[0])
        val digest = MessageDigest.getInstance("SHA-256")
        model.inputStream().use { input -> val buffer=ByteArray(1024*1024); while(true) {
            val count=input.read(buffer); if(count<0) break; digest.update(buffer,0,count)
        } }
        val hash=digest.digest().joinToString("") { "%02x".format(it) }
        require(hash == args[3]) { "Real model checksum mismatch" }
        val metadata=GgufMetadataParser.read(model)
        fun rss(key:String):Long? = File("/proc/self/status").readLines().firstOrNull { it.startsWith("$key:") }
            ?.substringAfter(':')?.trim()?.substringBefore(' ')?.toLongOrNull()
        val report=JSONObject().put("schemaVersion",1).put("scope","Linux x86_64 CPU host; not Android or physical ARM64")
            .put("sourceSha",args[2]).put("engineCommit","09338b85e8b230742fa56f93a1d9f0bf006ca2d3")
            .put("modelSha256",hash).put("modelBytes",model.length()).put("architecture",metadata.architecture)
            .put("threads",4).put("context",512).put("batch",256).put("microbatch",128).put("kvPrecision","f16")
            .put("temperature",0).put("seed",42).put("backend","CPU").put("nativeToolExecutionVerified",false)
            .put("rssBeforeLoadKb",rss("VmRSS")).put("modelEstimate",metadata.estimate(model.length(),512).estimatedWorkingSetBytes)
        NativeBindings.ensureLibrary()
        try {
            NativeBindings.beginOperation()
            val started=System.nanoTime()
            require(NativeBindings.load(model.canonicalPath.toByteArray(),512,4)==512)
            report.put("loadMillis",(System.nanoTime()-started)/1_000_000.0)
            val rows=JSONArray()
            for (fixture in CortexCognition.fixtures) {
                NativeBindings.beginOperation()
                var ttft:Long?=null
                val generationStarted=System.nanoTime()
                val sink=NativeTokenSink { if(ttft==null) ttft=System.nanoTime()-generationStarted }
                val roles=arrayOf("user".toByteArray()); val contents=arrayOf(fixture.prompt.toByteArray())
                val row=JSONObject().put("caseId",fixture.id).put("maxOutputTokens",fixture.maxTokens)
                try {
                    val tokens=if(fixture.jsonObject) NativeBindings.generateJson(roles,contents,0f,fixture.maxTokens,42,sink)
                        else NativeBindings.generate(roles,contents,0f,fixture.maxTokens,42,sink)
                    val output=sink.finish()
                    val metrics=NativeTimingMetrics.from(NativeBindings.metrics())!!
                    row.put("passed",CortexCognition.grade(fixture.id,output)).put("generatedTokens",tokens)
                        .put("wholeGenerationMillis",(System.nanoTime()-generationStarted)/1_000_000.0)
                        .put("ttftMillis",ttft?.div(1_000_000.0)).put("prefillTokens",metrics.prefillTokens)
                        .put("reusedPromptTokens",metrics.reusedPromptTokens).put("prefillMicros",metrics.prefillMicros)
                        .put("decodedTokens",metrics.decodedTokens).put("decodeMicros",metrics.decodeMicros)
                        .put("samplingMicros",metrics.samplingMicros).put("cachedTokenPositions",metrics.cachedTokenPositions)
                } catch (_: Exception) { row.put("passed",false).put("failure","runtime_or_validator_rejected") }
                rows.put(row)
            }
            report.put("cases",rows).put("rssAfterTrialsKb",rss("VmRSS")).put("processPeakRssKb",rss("VmHWM"))
                .put("memoryDefinition","/proc/self/status observations for the whole JVM/native process; VmHWM is lifetime process high-water RSS, not model allocation")
                .put("qualityDefinition","Four fixed exact validators; single trial per task. Not a general reasoning or tool benchmark.")
        } finally { NativeBindings.unload() }
        File(args[1]).writeText(report.toString(2)+"\n")
        println("REAL_MODEL_PROBE_RECORDED hash=$hash architecture=${metadata.architecture}")
    }
}
