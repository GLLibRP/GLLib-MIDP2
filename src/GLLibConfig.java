// 
// Decompiled by Procyon v0.6.0
// 

class GLLibConfig
{
    public static int screenWidth;
    public static int screenHeight;
    public static boolean useSystemGc;
    public static int lowMemoryLimit;
    public static boolean useFrameDT;
    public static boolean platformRequestOnExit;
    public static boolean disableNotifyDestroyed;
    public static boolean useSafeFillRect;
    public static boolean useDrawLineClippingBug;
    public static boolean useSafeDrawRegion;
    public static boolean useSoftwareDoubleBuffer;
    
	///Will force the double buffer to be sqaure, using the larger of W and H for the size (used to account for screen rotations).
	/// &warning Only applies if useSoftwareDoubleBuffer is set to TRUE.
	/// 
	/// <code>
	///    Default MIDP 1          : false<br>
	///    Default MIDP 1 NOKIA    : false<br>
	///    Default MIDP 1 SPRINT   : false<br>
	///    Default MIDP 2          : false    // Warning, be carefull<br>
	///    Default MIDP 2 NOKIA    : false    // Warning, be carefull<br>
	///    Default MIDP 2 SPRINT   : false    // Warning, be carefull<br>
	///    Default DOJA            : false    // Warning, be carefull<br>
	///    Default BLACKBERRY      : false<br>
	///    Default WIPI_JAVA       : false<br>
	///    Default DOCOMO          : false    // Warning, be carefull<br>
	///    Default MIDP 2 SOFTBANK : false    // Warning, be carefull<br>
	///    Default DOCOMO_STAR     : false    // Warning, be carefull<br>
	///    Default MIDP 2 DANGER   : false<br>
	///    Default MIDP 2 SAMSUNG  : false    // Warning, be carefull<br>
	/// </code>
	public static final boolean useSoftwareDoubleBufferLarge                   = false;    // Warning, you should not use/modify this option for this plateform without caution : MIDP2
	
    public static int FPSLimiter;
    public static boolean useSleepInsteadOfYield;
    public static boolean useCallSerially;
    public static boolean useServiceRepaints;
    public static boolean useFakeInterruptHandling;
    public static int FakeInterruptThreshold;
    public static boolean useDrawPartialRGB;
    public static boolean MIDP2forceNonFullScreen;
    public static boolean softkeyOKOnLeft;
    public static int keycodeLeftSoftkey;
    public static int keycodeRightSoftkey;
    public static int keycodeFire;
    public static int keycodeUp;
    public static int keycodeDown;
    public static int keycodeLeft;
    public static int keycodeRight;
    public static boolean useKeyAccumulation;
    public static boolean useAbsoluteValueOfKeyCode;
    public static boolean useBugFixMultipleKeyPressed;
    public static boolean useFlashLightInsteadOfVibration;
    public static int math_fixedPointBase;
    public static int math_angleFixedPointBase;
    public static boolean math_AtanUseCacheTable;
    public static boolean text_useStringCache;
    public static boolean text_useInternalUTF8Converter;
    public static boolean sound_enable;
    public static int sound_numberOfChannels;
    public static boolean sound_enableThread;
    public static boolean sound_useJSR135;
    public static boolean sound_useCachedPlayers;
    public static boolean sound_useRealizedPlayers;
    public static boolean sound_usePrefetchedPlayers;
    public static boolean sound_useSetMediaTimeBeforePlay;
    public static boolean sound_useFakeMediaDuration;
    public static boolean sound_useFreeChannelOnStop;
    public static boolean sound_useStopSoundsOnInterrupt;
    public static boolean sound_useSetLevel;
    public static int pack_skipbufferSize;
    public static boolean pack_keepLoaded;
    public static boolean pack_dbgDataAccess;
    public static boolean pack_useBlackBerryGZipDecompression;
    public static boolean pack_supportLZMADecompression;
    public static boolean rms_usePackRead;
    public static boolean rms_useSharing;
    public static boolean tileset_useTileShift;
    public static int tileset_maxLayerCount;
    public static boolean tileset_useIndexAsShort;
    public static int sprite_animFPS;
    public static int MAX_SPRITE_PALETTES;
    public static int MAX_FLIP_COUNT;
    public static int TMP_BUFFER_SIZE;
    public static int PNG_BUFFER_SIZE;
    public static int FIXED_PRECISION;
    public static boolean sprite_useNokiaUI;
    public static boolean sprite_useDynamicPng;
    public static boolean sprite_usePrecomputedCRC;
    public static boolean sprite_useBSpriteFlags;
    public static boolean sprite_useCreateRGB;
    public static boolean sprite_useGifHeader;
    public static boolean sprite_useLoadImageWithoutTransf;
    public static boolean sprite_useTransfRot;
    public static boolean sprite_useTransfFlip;
    public static boolean sprite_usePrecomputedFrameRect;
    public static boolean sprite_useBugFixImageOddSize;
    public static boolean sprite_useDrawRegionClipping;
    public static boolean sprite_useNokia7650DrawPixelBug;
    public static boolean sprite_drawPixelClippingBug;
    public static boolean sprite_fillRoundRectBug;
    public static boolean sprite_drawRegionFlippedBug;
    public static boolean sprite_useDrawStringSleep;
    public static int SLEEP_DRAWSTRINGB;
    public static boolean sprite_useCreateRGBTransparencyBug;
    public static boolean sprite_drawRGBTransparencyBug;
    public static boolean sprite_useSingleDirectGraphics;
    public static boolean sprite_useSingleImageForAllModules;
    public static boolean sprite_fpsRegion;
    public static boolean sprite_useCacheFlipXY;
    public static boolean sprite_ModuleMapping_useModuleImages;
    public static boolean sprite_useCacheRGBArrays;
    public static boolean sprite_RGBArraysUseDrawRGB;
    public static boolean sprite_useTruncatedRGBBuffer;
    public static boolean sprite_useSkipFastVisibilityTest;
    public static boolean sprite_useModuleMapping;
    public static int MAX_MODULE_MAPPINGS;
    public static boolean sprite_useSingleArrayForFMAF;
    public static boolean sprite_useExternImage;
    public static boolean sprite_useModuleDataOffAsShort;
    public static boolean sprite_useCachePool;
    public static boolean sprite_usePixelFormat8888;
    public static boolean sprite_usePixelFormat4444;
    public static boolean sprite_usePixelFormat1555;
    public static boolean sprite_usePixelFormat0565;
    public static boolean sprite_useEncodeFormatI2;
    public static boolean sprite_useEncodeFormatI4;
    public static boolean sprite_useEncodeFormatI16;
    public static boolean sprite_useEncodeFormatI64RLE;
    public static boolean sprite_useEncodeFormatI127RLE;
    public static boolean sprite_useEncodeFormatI256RLE;
    public static boolean sprite_useEncodeFormatI256;
    public static boolean sprite_useNonInterlaced;
    public static boolean sprite_useModuleXY;
    public static boolean sprite_useModuleXYShort;
    public static boolean sprite_useModuleWHShort;
    public static boolean sprite_useIndexExFmodules;
    public static boolean sprite_useFMOffShort;
    public static boolean sprite_alwaysBsNfm1Byte;
    public static boolean sprite_useFMPalette;
    public static boolean sprite_useHyperFM;
    public static boolean sprite_alwaysBsNoFmStart;
    public static boolean sprite_useAfOffShort;
    public static boolean sprite_alwaysBsNoAfStart;
    public static boolean sprite_useIndexExAframes;
    public static boolean sprite_useOperationRecord;
    public static boolean sprite_useOperationRect;
    public static boolean sprite_useOperationMark;
    public static boolean sprite_useModuleUsageFromSprite;
    public static boolean sprite_fontUseOneFramePerLetter;
    public static boolean sprite_fontBackslashChangePalette;
    public static boolean sprite_useResize;
    public static int sprite_useGenPalette;
    public static boolean sprite_useMultipleModuleTypes;
    public static boolean sprite_useModuleColorAsByte;
    public static boolean sprite_useFrameRects;
    public static boolean sprite_alwaysBsSkipFrameRc;
    public static boolean sprite_useFrameCollRC;
    public static boolean sprite_useDeactivateSystemGc;
    public static boolean sprite_debugLoading;
    public static boolean sprite_debugErrors;
    public static boolean sprite_debugUsedMemory;
    public static boolean sprite_debugModuleUsage;
    public static boolean sprite_debugColision;
    public static boolean sprite_newTextRendering;
    public static int MAX_WRAP_TEXT_INFO;
    public static int xplayer_XPLAYER_VERSION;
    public static boolean xplayer_ENABLE_DEBUG;
    public static boolean xplayer_ENABLE_TIMEOUT;
    public static int xplayer_CONN_TIMEOUT;
    public static boolean xplayer_HTTP_NO_CANCEL;
    public static boolean xplayer_USE_HTTP_POST;
    public static boolean xplayer_CARRIER_USSPRINT;
    public static boolean xplayer_CARRIER_USNEXTEL;
    public static boolean xplayer_CARRIER_USCINGULAR_ORANGE;
    public static boolean xplayer_CARRIER_USCINGULAR_BLUE;
    public static boolean xplayer_CARRIER_USVIRGIN;
    public static boolean xplayer_ENABLE_M7_SUPPORT;
    public static boolean xplayer_CARRIER_MXTELCEL;
    public static boolean xplayer_USE_BUG_FIX_MESSAGE_SIZE;
    public static boolean xplayer_ENABLE_MULTIPLAYER;
    public static boolean xplayer_ENABLE_DUAL_TCP;
    public static boolean xplayer_ENABLE_PLAYER_SPECIFIC_DATA;
    public static boolean xplayer_ENABLE_FIND_PLAYER;
    public static int xplayer_KEEP_ALIVE_TIME;
    public static int doja_ScratchPad_EOF;
    public static int doja_ScratchPad_SaveGameFile;
    public static int doja_ScratchPad_CreditsFile;
    public static int doja_Network_NoError;
    public static int doja_Network_ErrorNoNetwork;
    public static int doja_Network_ErrorNoNetworkAccess;
    public static int doja_Network_ErrorNoCredits;
    public static int pathfinding_MaxNode;
    public static boolean pathfinding_Debug;
    
    //Enables touch pad functionality
	/// 
	/// <code>
	///    Default MIDP 1          : false<br>
	///    Default MIDP 1 NOKIA    : false<br>
	///    Default MIDP 1 SPRINT   : false<br>
	///    Default MIDP 2          : false<br>
	///    Default MIDP 2 NOKIA    : false<br>
	///    Default MIDP 2 SPRINT   : false<br>
	///    Default DOJA            : false<br>
	///    Default BLACKBERRY      : false<br>
	///    Default WIPI_JAVA       : false<br>
	///    Default DOCOMO          : false<br>
	///    Default MIDP 2 SOFTBANK : false<br>
	///    Default DOCOMO_STAR     : false<br>
	///    Default MIDP 2 DANGER   : false<br>
	///    Default MIDP 2 SAMSUNG  : false<br>
	/// </code>
    public static boolean use_touchScreen = true;
    
    static {
        GLLibConfig.screenWidth = 0;
        GLLibConfig.screenHeight = 0;
        GLLibConfig.useSystemGc = true;
        GLLibConfig.lowMemoryLimit = 0;
        GLLibConfig.useFrameDT = true;
        GLLibConfig.platformRequestOnExit = true;
        GLLibConfig.disableNotifyDestroyed = false;
        GLLibConfig.useSafeFillRect = false;
        GLLibConfig.useDrawLineClippingBug = false;
        GLLibConfig.useSafeDrawRegion = true;
        GLLibConfig.useSoftwareDoubleBuffer = false;
        GLLibConfig.FPSLimiter = 25;
        GLLibConfig.useSleepInsteadOfYield = true;
        GLLibConfig.useCallSerially = false;
        GLLibConfig.useServiceRepaints = true;
        GLLibConfig.useFakeInterruptHandling = false;
        GLLibConfig.FakeInterruptThreshold = 3000;
        GLLibConfig.useDrawPartialRGB = false;
        GLLibConfig.MIDP2forceNonFullScreen = false;
        GLLibConfig.softkeyOKOnLeft = true;
        GLLibConfig.keycodeLeftSoftkey = -6;
        GLLibConfig.keycodeRightSoftkey = -7;
        GLLibConfig.keycodeFire = -5;
        GLLibConfig.keycodeUp = -1;
        GLLibConfig.keycodeDown = -2;
        GLLibConfig.keycodeLeft = -3;
        GLLibConfig.keycodeRight = -4;
        GLLibConfig.useKeyAccumulation = true;
        GLLibConfig.useAbsoluteValueOfKeyCode = false;
        GLLibConfig.useBugFixMultipleKeyPressed = false;
        GLLibConfig.useFlashLightInsteadOfVibration = false;
        GLLibConfig.math_fixedPointBase = 8;
        GLLibConfig.math_angleFixedPointBase = 8;
        GLLibConfig.math_AtanUseCacheTable = true;
        GLLibConfig.text_useStringCache = true;
        GLLibConfig.text_useInternalUTF8Converter = false;
        GLLibConfig.sound_enable = true;
        GLLibConfig.sound_numberOfChannels = 2;
        GLLibConfig.sound_enableThread = true;
        GLLibConfig.sound_useJSR135 = true;
        GLLibConfig.sound_useCachedPlayers = false;
        GLLibConfig.sound_useRealizedPlayers = false;
        GLLibConfig.sound_usePrefetchedPlayers = false;
        GLLibConfig.sound_useSetMediaTimeBeforePlay = true;
        GLLibConfig.sound_useFakeMediaDuration = false;
        GLLibConfig.sound_useFreeChannelOnStop = false;
        GLLibConfig.sound_useStopSoundsOnInterrupt = true;
        GLLibConfig.sound_useSetLevel = true;
        GLLibConfig.pack_skipbufferSize = 256;
        GLLibConfig.pack_keepLoaded = false;
        GLLibConfig.pack_dbgDataAccess = false;
        GLLibConfig.pack_useBlackBerryGZipDecompression = false;
        GLLibConfig.pack_supportLZMADecompression = false;
        GLLibConfig.rms_usePackRead = false;
        GLLibConfig.rms_useSharing = false;
        GLLibConfig.tileset_useTileShift = true;
        GLLibConfig.tileset_maxLayerCount = 4;
        GLLibConfig.tileset_useIndexAsShort = false;
        GLLibConfig.sprite_animFPS = 25;
        GLLibConfig.MAX_SPRITE_PALETTES = 16;
        GLLibConfig.MAX_FLIP_COUNT = 3;
        GLLibConfig.TMP_BUFFER_SIZE = 256;
        GLLibConfig.PNG_BUFFER_SIZE = 256;
        GLLibConfig.FIXED_PRECISION = 8;
        GLLibConfig.sprite_useNokiaUI = false;
        GLLibConfig.sprite_useDynamicPng = false;
        GLLibConfig.sprite_usePrecomputedCRC = false;
        GLLibConfig.sprite_useBSpriteFlags = false;
        GLLibConfig.sprite_useCreateRGB = true;
        GLLibConfig.sprite_useGifHeader = false;
        GLLibConfig.sprite_useLoadImageWithoutTransf = false;
        GLLibConfig.sprite_useTransfRot = false;
        GLLibConfig.sprite_useTransfFlip = false;
        GLLibConfig.sprite_usePrecomputedFrameRect = false;
        GLLibConfig.sprite_useBugFixImageOddSize = false;
        GLLibConfig.sprite_useDrawRegionClipping = false;
        GLLibConfig.sprite_useNokia7650DrawPixelBug = false;
        GLLibConfig.sprite_drawPixelClippingBug = false;
        GLLibConfig.sprite_fillRoundRectBug = false;
        GLLibConfig.sprite_drawRegionFlippedBug = false;
        GLLibConfig.sprite_useDrawStringSleep = false;
        GLLibConfig.SLEEP_DRAWSTRINGB = 1;
        GLLibConfig.sprite_useCreateRGBTransparencyBug = false;
        GLLibConfig.sprite_drawRGBTransparencyBug = false;
        GLLibConfig.sprite_useSingleDirectGraphics = false;
        GLLibConfig.sprite_useSingleImageForAllModules = false;
        GLLibConfig.sprite_fpsRegion = false;
        GLLibConfig.sprite_useCacheFlipXY = false;
        GLLibConfig.sprite_ModuleMapping_useModuleImages = true;
        GLLibConfig.sprite_useCacheRGBArrays = false;
        GLLibConfig.sprite_RGBArraysUseDrawRGB = false;
        GLLibConfig.sprite_useTruncatedRGBBuffer = false;
        GLLibConfig.sprite_useSkipFastVisibilityTest = false;
        GLLibConfig.sprite_useModuleMapping = true;
        GLLibConfig.MAX_MODULE_MAPPINGS = 16;
        GLLibConfig.sprite_useSingleArrayForFMAF = false;
        GLLibConfig.sprite_useExternImage = false;
        GLLibConfig.sprite_useModuleDataOffAsShort = true;
        GLLibConfig.sprite_useCachePool = false;
        GLLibConfig.sprite_usePixelFormat8888 = true;
        GLLibConfig.sprite_usePixelFormat4444 = true;
        GLLibConfig.sprite_usePixelFormat1555 = true;
        GLLibConfig.sprite_usePixelFormat0565 = true;
        GLLibConfig.sprite_useEncodeFormatI2 = true;
        GLLibConfig.sprite_useEncodeFormatI4 = true;
        GLLibConfig.sprite_useEncodeFormatI16 = true;
        GLLibConfig.sprite_useEncodeFormatI64RLE = true;
        GLLibConfig.sprite_useEncodeFormatI127RLE = true;
        GLLibConfig.sprite_useEncodeFormatI256RLE = true;
        GLLibConfig.sprite_useEncodeFormatI256 = false;
        GLLibConfig.sprite_useNonInterlaced = false;
        GLLibConfig.sprite_useModuleXY = false;
        GLLibConfig.sprite_useModuleXYShort = false;
        GLLibConfig.sprite_useModuleWHShort = false;
        GLLibConfig.sprite_useIndexExFmodules = false;
        GLLibConfig.sprite_useFMOffShort = false;
        GLLibConfig.sprite_alwaysBsNfm1Byte = false;
        GLLibConfig.sprite_useFMPalette = false;
        GLLibConfig.sprite_useHyperFM = false;
        GLLibConfig.sprite_alwaysBsNoFmStart = false;
        GLLibConfig.sprite_useAfOffShort = false;
        GLLibConfig.sprite_alwaysBsNoAfStart = false;
        GLLibConfig.sprite_useIndexExAframes = false;
        GLLibConfig.sprite_useOperationRecord = false;
        GLLibConfig.sprite_useOperationRect = false;
        GLLibConfig.sprite_useOperationMark = false;
        GLLibConfig.sprite_useModuleUsageFromSprite = false;
        GLLibConfig.sprite_fontUseOneFramePerLetter = false;
        GLLibConfig.sprite_fontBackslashChangePalette = false;
        GLLibConfig.sprite_useResize = false;
        GLLibConfig.sprite_useGenPalette = 16;
        GLLibConfig.sprite_useMultipleModuleTypes = false;
        GLLibConfig.sprite_useModuleColorAsByte = false;
        GLLibConfig.sprite_useFrameRects = false;
        GLLibConfig.sprite_alwaysBsSkipFrameRc = false;
        GLLibConfig.sprite_useFrameCollRC = false;
        GLLibConfig.sprite_useDeactivateSystemGc = false;
        GLLibConfig.sprite_debugLoading = false;
        GLLibConfig.sprite_debugErrors = false;
        GLLibConfig.sprite_debugUsedMemory = false;
        GLLibConfig.sprite_debugModuleUsage = false;
        GLLibConfig.sprite_debugColision = false;
        GLLibConfig.sprite_newTextRendering = true;
        GLLibConfig.MAX_WRAP_TEXT_INFO = 100;
        GLLibConfig.xplayer_XPLAYER_VERSION = 1;
        GLLibConfig.xplayer_ENABLE_DEBUG = true;
        GLLibConfig.xplayer_ENABLE_TIMEOUT = false;
        GLLibConfig.xplayer_CONN_TIMEOUT = 30000;
        GLLibConfig.xplayer_HTTP_NO_CANCEL = false;
        GLLibConfig.xplayer_USE_HTTP_POST = false;
        GLLibConfig.xplayer_CARRIER_USSPRINT = false;
        GLLibConfig.xplayer_CARRIER_USNEXTEL = false;
        GLLibConfig.xplayer_CARRIER_USCINGULAR_ORANGE = false;
        GLLibConfig.xplayer_CARRIER_USCINGULAR_BLUE = false;
        GLLibConfig.xplayer_CARRIER_USVIRGIN = false;
        GLLibConfig.xplayer_ENABLE_M7_SUPPORT = false;
        GLLibConfig.xplayer_CARRIER_MXTELCEL = false;
        GLLibConfig.xplayer_USE_BUG_FIX_MESSAGE_SIZE = false;
        GLLibConfig.xplayer_ENABLE_MULTIPLAYER = false;
        GLLibConfig.xplayer_ENABLE_DUAL_TCP = false;
        GLLibConfig.xplayer_ENABLE_PLAYER_SPECIFIC_DATA = false;
        GLLibConfig.xplayer_ENABLE_FIND_PLAYER = false;
        GLLibConfig.xplayer_KEEP_ALIVE_TIME = 7000;
        GLLibConfig.doja_ScratchPad_EOF = -1;
        GLLibConfig.doja_ScratchPad_SaveGameFile = -1;
        GLLibConfig.doja_ScratchPad_CreditsFile = -1;
        GLLibConfig.doja_Network_NoError = -1;
        GLLibConfig.doja_Network_ErrorNoNetwork = 0;
        GLLibConfig.doja_Network_ErrorNoNetworkAccess = 1;
        GLLibConfig.doja_Network_ErrorNoCredits = 4;
        GLLibConfig.pathfinding_MaxNode = 400;
        GLLibConfig.pathfinding_Debug = false;
    }
}
