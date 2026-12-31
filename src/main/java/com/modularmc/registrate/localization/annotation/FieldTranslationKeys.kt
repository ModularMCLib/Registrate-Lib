package com.modularmc.registrate.localization.annotation

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
import org.objectweb.asm.ClassReader
import org.objectweb.asm.ClassVisitor
import org.objectweb.asm.FieldVisitor
import org.objectweb.asm.MethodVisitor
import org.objectweb.asm.Opcodes
import org.objectweb.asm.Type
import org.objectweb.asm.tree.FieldInsnNode
import org.objectweb.asm.tree.LdcInsnNode
import org.objectweb.asm.tree.MethodInsnNode
import org.objectweb.asm.tree.MethodNode

import java.io.InputStream

/** 只读取字节码，识别枚举常量、字符串常量和直接调用 Component.translatable 的静态初始化。 */
internal object FieldTranslationKeys {
	private val component = Type.getType(Component::class.java)
	private val mutableComponent = Type.getType(MutableComponent::class.java)
	private val translatable = Type.getMethodDescriptor(mutableComponent, Type.getType(String::class.java))

	class Fields(val keys: Map<String, String>, val enumConstants: Set<String>)

	fun read(stream: InputStream): Fields {
		val keys = Object2ObjectOpenHashMap<String, String>()
		val enumConstants = ObjectOpenHashSet<String>()
		val componentFields = ObjectOpenHashSet<String>()
		val reader = ClassReader(stream)
		reader.accept(
			object : ClassVisitor(Opcodes.ASM9) {
				override fun visitField(access: Int, name: String, descriptor: String, signature: String?, value: Any?): FieldVisitor? {
					val required = Opcodes.ACC_STATIC or Opcodes.ACC_FINAL
					if (access and required == required) {
						if (access and Opcodes.ACC_ENUM != 0) enumConstants.add(name)
						if (value is String) keys[name] = value
						if (descriptor == component.descriptor || descriptor == mutableComponent.descriptor) componentFields.add(name)
					}
					return null
				}

				override fun visitMethod(access: Int, name: String, descriptor: String, signature: String?, exceptions: Array<out String>?): MethodVisitor? {
					if (name != "<clinit>" || componentFields.isEmpty()) return null
					return object : MethodNode(Opcodes.ASM9) {
						override fun visitEnd() {
							val assigned = ObjectOpenHashSet<String>()
							for (instruction in instructions) {
								if (instruction !is FieldInsnNode || instruction.opcode != Opcodes.PUTSTATIC ||
									instruction.owner != reader.className || instruction.name !in componentFields
								) {
									continue
								}

								val key = if (assigned.add(instruction.name)) componentKey(instruction) else null
								if (key == null) keys.remove(instruction.name) else keys[instruction.name] = key
							}
						}
					}
				}
			},
			ClassReader.SKIP_DEBUG or ClassReader.SKIP_FRAMES,
		)
		return Fields(keys, enumConstants)
	}

	private fun componentKey(store: FieldInsnNode): String? {
		var call = store.previous as? MethodInsnNode ?: return null
		// Kotlin 在存储 Java 方法的非空返回值前可能插入 DUP、提示文本和空值检查。
		if (call.opcode == Opcodes.INVOKESTATIC && call.owner == "kotlin/jvm/internal/Intrinsics" &&
			call.name == "checkNotNullExpressionValue" && call.desc == "(Ljava/lang/Object;Ljava/lang/String;)V"
		) {
			val message = call.previous as? LdcInsnNode ?: return null
			val duplicate = message.previous
			if (message.cst !is String || duplicate?.opcode != Opcodes.DUP) return null
			call = duplicate.previous as? MethodInsnNode ?: return null
		}
		if (call.opcode != Opcodes.INVOKESTATIC || call.owner != component.internalName || call.name != "translatable" || call.desc != translatable) return null
		return (call.previous as? LdcInsnNode)?.cst as? String
	}
}
