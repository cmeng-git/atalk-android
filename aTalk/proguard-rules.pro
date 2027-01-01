# Add project specific ProGuard rules here.
# Ensure R8 retains fully qualified class names. But android policy requires improvement on Obfuscation.
# -dontobfuscate

# Preserve the line number information for debugging stack traces.
#-keepattributes SourceFile,LineNumberTable
#-keepattributes *Annotation*
#-renamesourcefileattribute SourceFile
# -dontusemixedcaseclassnames

#-keepclasseswithmembernames class * {
#    native <methods>;
#}

#-dontwarn com.yalantis.ucrop**
#-keep class com.yalantis.ucrop** { *; }
#-keep interface com.yalantis.ucrop** { *; }

# Ensure R8 retains their fully qualified names; else obfuscate causes aTalk to crash on launch.
-keep interface org.atalk.service.** { *; }
-keep class org.atalk.service.**.*Service { *; }
-keep interface net.java.sip.communicator.service.** { *; }
-keep class net.java.sip.communicator.service.**.*Service { *; }

# Must keep all OSGI Activator and related classes use in aTalk
-keep class **.*Activator { *; }
-keep class **.*Impl { *; }
-keep class **.SQLiteConfigurationStore { *; }

-keep class **.ConnectivityManagerListenerImpl { *; }
-keep class **.AppNotifications { *; }

-keep class net.java.sip.communicator.util.FileHandler { *; }
-keep class org.atalk.android.util.AndroidConsoleHandler { *; }

-keep class javax.media.** { *; }
-keep class net.java.sip.communicator.impl.neomedia.jmfext.** { *; }
# -keep class net.sf.fmj.**  { *; }
-keep class net.sf.fmj.media.**  { *; }
-keep class net.sf.fmj.registry.**  { *; }
-keep class net.sf.fmj.utility.**  { *; }

-keep class org.atalk.impl.neomedia.device.** { *; }
-keep class org.atalk.impl.neomedia.jmfext.media.** { *; }
-keep class org.atalk.impl.neomedia.codec.audio.** { *; }
-keep class org.atalk.impl.neomedia.codec.video.** { *; }
-keep class org.atalk.impl.neomedia.recording.BasicWavMux { *; }

# -dontwarn org.bouncycastle.**
-keep interface org.bouncycastle.** { *; }
#-keep class org.bouncycastle.** { *; }
-keep class org.bouncycastle.asn1.ASN1Encoding { *; }
-keep class org.bouncycastle.asn1.x509.** { *; }
-keep class org.bouncycastle.cert.** { *; }
-keep class org.bouncycastle.crypto.** { *; }
-keep class org.bouncycastle.jcajce.provider.keystore.** { *; }
-keep class org.bouncycastle.jcajce.provider.symmetric.PB* { *; }
-keep class org.bouncycastle.jce.provider.BouncyCastleProvider { *; }
-keep class org.bouncycastle.tls.** { *; }

-keep public class * extends java.security.Provider {
    public <init>(...);
    public <init>();
}

#-keep class ch.imvs.sdes4j.srtp.SrtpCryptoSuite {
#    public static final java.lang.String *;
#    public static final int *;
#}

# TokenCompleteTextView ProGuard Rules
-keep class com.tokenautocomplete.** { *; }
-keep class * extends com.tokenautocomplete.TokenCompleteTextView { *; }

# Translator ProGuard Rules
-keep class space.dynomake.libretranslate.type.** { *; }

# Smack / XMPP ProGuard Rules
-keep class de.measite.smack.** { *; }
-keep class org.igniterealtime.jbosh.** { *; }
-keep class org.jivesoftware.smack.** { *; }
#-keep class * implements org.jivesoftware.smack.initializer.SmackInitializer { *; }
#-keep class * implements org.jivesoftware.smack.provider.ProviderFileLoader { *; }
#-keep class * extends org.jivesoftware.smack.packet.ExtensionElement { *; }
#-keep class * extends org.jivesoftware.smack.packet.Stanza { *; }
#-keep class * extends org.jivesoftware.smack.packet.IQ { *; }
#-keep class * extends org.jivesoftware.smack.sasl.SASLMechanism {

-keep class org.jivesoftware.smackx.** { *; }
-keep class org.whispersystems.** { *; }

#    public <init>(...);
#}
-dontwarn org.hsluv.HsluvColorConverter
-dontwarn org.jivesoftware.smackx.stanza_content_encryption.element.ContentElement$Builder

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-dontwarn java.awt.**
-dontwarn java.applet.Applet
-dontwarn java.beans.**
-dontwarn javax.imageio.**
-dontwarn javax.sound.**
-dontwarn javax.swing.**

-dontwarn kotlinx.parcelize.Parcelize
-dontwarn org.osgi.annotation.versioning.ConsumerType
-dontwarn org.osgi.annotation.versioning.ProviderType
-dontwarn org.ietf.jgss.**

# Apache Commons Logging & HttpClient Rules: BOSH
-keep class org.apache.commons.logging.** { *; }
-keep class org.apache.http.** { *; }
-dontwarn org.apache.commons.logging.**
-dontwarn org.apache.log4j.**
-dontwarn org.apache.http.**




