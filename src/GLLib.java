import javax.microedition.rms.*;

import java.util.*;
import java.io.*;
import javax.microedition.lcdui.*;

//--------------------------------------------------------------------------------------------------------------------
/// The GLLib class is the main class to do a game creation at Gameloft. The GLLib main function is to be the hearth of
/// your game, it impletements Runnable by starting a Thread.
/// The GLLib provides the developer with methods to handle game key events by doing the mapping to your device.
/// Package management for your resources is also provided by the GLLib class. You have acces also to basic math support.
//--------------------------------------------------------------------------------------------------------------------
public abstract class GLLib extends javax.microedition.lcdui.Canvas implements Runnable
{
	/// GLLib : Core System.
	/// all low level phone integration
	
	/// Graphics context where all rendering operation will happen. this graphic context can be changed/reseted with SetCurrentGraphics
	///!see SetCurrentGraphics
	static public javax.microedition.lcdui.Graphics				g 		= null;
	
	/// reference on the latest gaphic context as passed by paint() or the double buffer graphic context if zJYLibConfig.useSoftwareDoubleBuffer is true
	static protected javax.microedition.lcdui.Graphics s_lastPaintGraphics = null;
	
	// reference to screen graphics as passed to paint. Will never change. Needed since other graphics context may point to double buffers.
	static public javax.microedition.lcdui.Graphics s_screenGraphics     = null;
	
	// Allow way to check debug through java constant.
	final static boolean k_DEBUG = /*DEBUG_OUTPUT_CONSOLE*/true;

	/// Pause state of the game. True if the game is paused.
	static boolean 			s_game_isPaused;
		
	/// Current game state.
	static int s_game_state = 0;
		
	/// Current time when the frame started.
	private static long 			s_game_timeWhenFrameStart;
		
	/// Similar to s_game_timeWhenFrameStart but internally used for GLLibConfig.useFakeInterruptHandling
	static long                                               s_game_lastFrameTime        = 0;
		
	/// Interrupt notifier. Set to true when an interrupt occured.
	static boolean 			s_game_interruptNotify;
		
	/// Screen Width of your device
	static private int 		s_screenWidth 		= GLLibConfig.screenWidth;
	/// Screen Height of your device
	static private int 		s_screenHeight 		= GLLibConfig.screenHeight;
		
	/// reference to the display
	static Display 			s_display;

	/// Multi-entry control. To be sure that we are only once into the paint method.
	private static boolean 	s_game_isInPaint;
		
	/// Reference to the application. Usually its a reference to a midlet (or IApplication for doja).
	/*private*/ static 			javax.microedition.midlet.MIDlet 	s_application;
		
	/// Idle time to reach "ideal" fps. Allow to limit the frame rate on very powerful phones<br>
	/// Max fps = 1000/m_FPSLimiter
	private static int 		m_FPSLimiter 		= 1000/GLLibConfig.FPSLimiter;
		
	/// Time tracker to compute the frame limiter.
	private static long 	m_frameCoheranceTimer;
		
	/// Allows user to overwrite sleep duration used per frame. Only used when allowCustomSleepTime is TRUE
	private static int      m_customSleepTime   = -1;
		
	/// Software double buffer image. &note Non null only if GLLibConfig.useSoftwareDoubleBuffer is true.
	private static Image 	   m_imgBackBuffer 		= null;
		
	/// Software double buffer graphic context. &note Non null only if GLLibConfig.useSoftwareDoubleBuffer is true.
	private static Graphics    m_gBackBuffer 		= null;
		
	/// Allows turning off of the backbuffer
	private static boolean m_bBackBufferEnabled = true;

	/// Delta time between the previous frame and this one. &note valid only if GLLibConfig.useFrameDT is true.
	public static int 			s_game_frameDT;
		
	/// End time of the previous frame. &note valid only if GLLibConfig.useFrameDT is true.
	static private long s_game_frameDTTimer;
		
	/// Total game execution time. &note valid only if GLLibConfig.useFrameDT is true.
	static int 			s_game_totalExecutionTime;
		
	/// Average fps * 100. &note valid only if GLLibConfig.useFrameDT is true.
	static int 			s_game_FPSAverage;

	/// Current frame number. Increased every frame.
	static int 				s_game_currentFrameNB;
		
	/// The only instance of this GLLib class
	static GLLib s_gllib_instance;
		
	/// Flag that indicates that a call to platformRequest is pending
	static boolean                                            s_bPlatformRequestPending   = false;

	 /// Stores the url that will be opened in the next call to platformRequest
	private static String                                     s_urlPlatformRequest        = null;
	
	/// Current key state bufferised. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static byte[] s_keyState;
	
	/// RealTime key buffer. User should use s_keyState instead. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static byte[] s_keyStateRT
	
	///  Untranslated value of the last keycode. Used before passing through Game_TranslateKeyCode. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static int s_keyLastKeyPressUntranslatedCode = -9999;
	
	///  Last key state obtained through getKeyStates(). &note valid only if GLLibConfig.useKeyAccumulation is true and if using GameCanvas. 
    static int s_keyLastKeyStates;
	
	/// Key indice of the key which had an event. -1 if no event. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static int s_game_keyEventIndex;
	
	/// Key indice of the key that was just pressed. -1 if no key was just pressed. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static int s_game_keyJustPressed;
	
	/// Time of the last key press. &note valid only if GLLibConfig.useKeyAccumulation is true. 
    static long s_game_keyPressedTime;
    
	/// Timer used to disable keys
	private static int      s_keysDisabledTimer;
	
	/// keycode table for each key, for standard key
	private static java.util.Hashtable standardKeyTable;
	
	/// keycode table for each key, for game action key
	private static java.util.Hashtable gameActionKeyTable;
	
	/// Previous frame keys pressed. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_keys_pressed;
	
	/// Previous frame keys released. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_keys_released;
	
	/// Previous frame keys state. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_keys_state;
	
	/// Current keys state. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_current_keys_state;
	/// Current keys pressed. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_current_keys_pressed;
	/// Current keys released. &note is valid only if GLLibConfig.useKeyAccumulation is false.
	static int 			m_current_keys_released;
    /// Previous key pressed. &note is valid only if GLLibConfig.useKeyAccumulation is false.
    public static int          m_last_key_pressed = -9999;
    
	/// Fixed point value for number 1.
	final static int 	s_math_F_1		= 1 << GLLibConfig.math_fixedPointBase;
	/// Fixed point value for number 0.5.
	final static int 	s_math_F_05		= (s_math_F_1>>1);

    static Random s_math_random;
	
	/// x coordinate of orthogonal projection of point on a segment using Math_distPointLine
	static int 			s_Math_distPointLineX;
	/// y coordinate of orthogonal projection of point on a segment using Math_distPointLine
	static int 			s_Math_distPointLineY;
	
	
	/// x coordinate of intersection point of 2 segment using Math_segmentIntersect
	static int s_Math_intersectX = 0;
	
	/// y coordinate of intersection point of 2 segment using Math_segmentIntersect
	static int s_Math_intersectY = 0;
	
	/// return value of Math_segmentIntersect if there is no intersection
	static final int MATH_SEGMENTINTERSECT_DONT_INTERSECT = 0;
	
	/// return value of Math_segmentIntersect if there is no or full intersection because both segment are colinear
	static final int  MATH_SEGMENTINTERSECT_COLLINEAR = -1;
	
	/// return value of Math_segmentIntersect if there is an intersection
	static final int MATH_SEGMENTINTERSECT_DO_INTERSECT = 1;
	  
	private static int 	Math_quickSortIndices_nbItemPerValue;
	private static int 	Math_quickSortIndices_itemNb;
	private static int[]Math_quickSortIndices_result;
	private static int[]Math_quickSortIndices_data;
	
	/// x coordinate of bezier interpolated value through Math_Bezier2D or Math_Bezier3D
	static int 			s_math_bezierX;
	/// y coordinate of bezier interpolated value through Math_Bezier2D or Math_Bezier3D
	static int 			s_math_bezierY;
	/// z coordinate of bezier interpolated value through Math_Bezier3D
	static int 			s_math_bezierZ;

	/// cosine table
	private static int 	s_math_cosTable[];
	/// sqrt table
	private static int 	s_math_sqrtTable[];
	/// atan table
	///!note only if GLLibConfig.useAtanTable is set to true
	private static int 	s_math_aTanTable[];
	
	/// angle fixed point multiplier eg one degree in fixed point base.(not equal to Math_DegreeToFixedPointAngle(1))
	final static int Math_AngleMUL = 1 << GLLibConfig.math_angleFixedPointBase;
	/// 90 in fixed point
	final static int Math_Angle90 = Math_DegreeToFixedPointAngle(90);
	/// 180 in fixed point
	final static int Math_Angle180 = Math_DegreeToFixedPointAngle(180);
	/// 270 in fixed point
	final static int Math_Angle270 = Math_DegreeToFixedPointAngle(270);
	/// 360 in fixed point
	final static int Math_Angle360 = Math_DegreeToFixedPointAngle(360);
	
	//------------------------------------------------------------------------------
	//------------------------------------------------------------------------------
	//------------------------------------------------------------------------------
	//--- Fixed Point Constants and Variables
	//------------------------------------------------------------------------------
	//------------------------------------------------------------------------------
	//------------------------------------------------------------------------------

	
	// PI in Fixed Point with 29 bits precision readjusted to current GLLib precision
	final static int Math_FixedPoint_PI = 1686629713 >> (29 - GLLibConfig.math_fixedPointBase);

	// E (Euler's number) in Fixed Point with 29 bits precision readjusted to current GLLib precision
	final static int Math_FixedPoint_E =  1459366444 >> (29 - GLLibConfig.math_fixedPointBase);

	// Ratio between Radians and Degrees in Fixed point
	private final static int ratioRadiansToDegrees = Math_FixedPoint_Divide(180 << GLLibConfig.math_fixedPointBase, Math_FixedPoint_PI);

	// Ratio between Degrees and GLLib Angle Fixed Point in Fixed point
	private final static int ratioDegreesToAngleFixedPoint = Math_FixedPoint_Divide(1 << GLLibConfig.math_angleFixedPointBase, 360);
	
	static final int 	MATH_INTERSECT_NO_INTERSECT 	= 0;
	static final int 	MATH_INTERSECT_ONE_POINT		= (1 << 1);
	static final int 	MATH_INTERSECT_TWO_POINTS		= (1 << 2);

	static int s_Math_intersectPoints[][] = new int[2][2];
	
    ////////////////////////////
    //////// GLLib File ////////
    ////////////////////////////
	
	final public static int ARRAY_BYTE 	= 0;
	final public static int ARRAY_SHORT 	= 1;
	final public static int ARRAY_INT 		= 2;

	// Pack data source (file system, rms or memory buffer)
    int s_pack_dataSource = 0;

    private static InputStream m_stream = null;
    private static boolean m_streamMark = false;
    private static String m_streamId = null;
    private static int m_streamSubPack = 0;
    private static int m_streamSize = 0;
    private static int[] m_resOffset = null;
    private static byte[] m_res = null;
	
	/// Current pack file filename. Null if none is open.
	private static String		s_pack_filename;

	/// Current pack input stream. Null if none is open.
	private static InputStream  s_pack_is;
	
    // Pack memory buffer source - if the pack it's loaded from a memory buffer
    private static byte[] s_pack_memBufSrc = null;

    // Pack memory buffer offset
    private static int s_pack_memBufSrcOff = 0;

	/// Current offset in current Stream. 0 if none is open.
	private static int 			s_pack_curOffset;

	/// Number of data in data file.
	private static short 		s_pack_nbData;
	
	/// Array which contains offsets of each data inside it's subpack file.
	private static int[] 		s_pack_offset;

	/// Number of subpacks for this package.
	private static short 		s_pack_subPack_nbOf;

	/// Subpack division of the package (FAT).
	private static short[] 		s_pack_subPack_fat;

	/// Current subpack file filename. Null if none is open.
	private static String 		s_pack_subPack_filename;

	/// Currently opened subpack.
	private static int 			s_pack_subPack_curSubPack;

	/// Mime type of last data that have been read through Pack_Read.
	static int 					s_pack_lastDataReadMimeType;

	/// Compression status of last data that have been read through Pack_Read.
	private static boolean		s_pack_lastDataIsCompress;
	
	/// Skip buffer. Used only if needed.
	private static byte 		s_Pack_SkipBuffer[];

	/// MIME type array. Stored as UTF-8.
	static byte[][]MIME_type;

	/// Used to store the binary data loaded, only if pack_keepLoaded=true.
	/// This system need an index file called : 999.
	/// Its format should be :
	///		- 1 x int : pack and subpack count
	///		- foreach:
	///					- int    : filename length
	///					- byte[] : filename
	///					- int    : file size
	private static byte[][]		s_pack_BinaryCache;
	private static Hashtable	s_pack_HashIndex;
	private static Hashtable	s_pack_HashSize;
	
	static final int kPackSourceFileSystem = 1,
		kPackSourceRMS = 2,
		kPackSourceMemoryBuffer = 3;
	
	//lzma
    static byte[] m_Buffer;
    static int m_inSize;
    static long m_Range;
    static long m_Code;
    static int m_ExtraBytes;
    static byte[] m_outStream;
    static int inputIndex;
	private	static short[] m_lzmaInternalData;


	static final int kNumBitModelTotalBits = 11;
	static final int kBitModelTotal	= (1 <<	kNumBitModelTotalBits);
	static final int tkNumMoveBits = 5;

	static final int  LZMA_BASE_SIZE = 1846;
	static final int  LZMA_LIT_SIZE	= 768;

	static final int  LZMA_RESULT_OK = 0;
	static final int  LZMA_RESULT_DATA_ERROR = 1;
	static final int  LZMA_RESULT_NOT_ENOUGH_MEM = 2;

	static final int kNumStates	= 12;
	static final int kNumPosBitsMax	= 4;
	static final int kNumLenToPosStates	= 4;
	static final int kNumPosSlotBits = 6;
	static final int kStartPosModelIndex = 4;
	static final int kEndPosModelIndex = 14;
	static final int kNumFullDistances = (1	<< (kEndPosModelIndex >> 1));
	static final int kNumAlignBits = 4;
	static final int kAlignTableSize = (1 << kNumAlignBits);
	static final int IsMatch = 0;
	static final int IsRep = IsMatch + (kNumStates << kNumPosBitsMax);
	static final int IsRepG0 = IsRep + kNumStates;
	static final int IsRepG1 = IsRepG0 + kNumStates;
	static final int IsRepG2 = IsRepG1 + kNumStates;
	static final int IsRep0Long	= IsRepG2 +	kNumStates;
	static final int PosSlot = IsRep0Long +	(kNumStates	<< kNumPosBitsMax);
	static final int SpecPos = PosSlot + (kNumLenToPosStates <<	kNumPosSlotBits);
	static final int Align = SpecPos + kNumFullDistances - kEndPosModelIndex;
	static final int LenCoder =	Align +	kAlignTableSize	;
	static final int kNumPosStatesMax =	(1 << kNumPosBitsMax);
	static final int kLenNumLowBits	= 3;
	static final int kLenNumLowSymbols = (1	<< kLenNumLowBits);
	static final int kLenNumMidBits	= 3;
	static final int kLenNumMidSymbols = (1	<< kLenNumMidBits);
	static final int kLenNumHighBits = 8;
	static final int kLenNumHighSymbols	= (1 <<	kLenNumHighBits);
	static final int kMatchMinLen =	2;
	static final int LenChoice = 0;
	static final int LenChoice2	= LenChoice	+ 1;
	static final int LenLow	= LenChoice2 + 1;
	static final int LenMid	= LenLow + (kNumPosStatesMax <<	kLenNumLowBits);
	static final int LenHigh = LenMid +	(kNumPosStatesMax << kLenNumMidBits);
	static final int kNumLenProbs =	LenHigh	+ kLenNumHighSymbols;
	static final int RepLenCoder = LenCoder	+ kNumLenProbs;
	static final int Literal = RepLenCoder + kNumLenProbs;
	static final int kNumMoveBits =	5;
	static final int kNumTopBits = 24;
	static final int kTopValue = (1	<< kNumTopBits);

	/// Constant for centering text and images horizontally around the anchor point
	final static int HCENTER 	= 1;

	/// Constant for centering  text and images images vertically around the anchor point.
	final static int VCENTER 	= 2;

	/// Constant for positioning the anchor point of text and images to the left of the text or image.
	final static int LEFT 		= 4;

	/// Constant for positioning the anchor point of text and images to the right of the text or image.
	final static int RIGHT 		= 8;

	/// Constant for positioning the anchor point of text and images above the text or image.
	public final static int TOP 		= 16;

	/// Constant for positioning the anchor point of text and images below the text or image
	/// Constant for positioning the anchor point of text and images below the text or image
	final static int BOTTOM 	= 32;

	/// Constant for the SOLID stroke style.
	final static int SOLID 	= 0;

	/// Constant for the DOTTED stroke style.
	final static int DOTTED 	= 1;


	/// No transform is applied
	final static int TRANS_NONE = 0;

	/// causes the specified image region to be rotated clockwise by 90 degrees.
	final static int TRANS_ROT90 = 5;

	/// causes the specified image region to be rotated clockwise by 180 degrees.
	final static int TRANS_ROT180 = 3;

	/// causes the specified image region to be rotated clockwise by 270 degrees.
	final static int TRANS_ROT270 = 6;

	/// causes the specified image region to be reflected about its vertical center.
	final static int TRANS_MIRROR = 2;

	/// causes the specified image region to be reflected about its vertical center and then rotated clockwise by 90 degrees.
	final static int TRANS_MIRROR_ROT90 = 7;

	/// causes the specified image region to be reflected about its vertical center and then rotated clockwise by 180 degrees.
	final static int TRANS_MIRROR_ROT180 = 1;

	/// causes the specified image region to be reflected about its vertical center and then rotated clockwise by 270 degrees.
	final static int TRANS_MIRROR_ROT270 = 4;
	
	/// buffer to prevent too many consecutive Vibrate call
	private static long m_nextTimeVibrationAllowed;
	
	static int Stream_readOffset;
    
	// basic function for text handling ie load a text package and get a string
    
	/// number of string in this text pack
	static int text_nbString;

	/// encoding for text (UTF-8 by default)
	static String text_encoding = "UTF-8";

	/// array to store the text
	static private byte [] text_array;

	/// offset of the string in the text array
	static private int [] text_arrayOffset;

	/// array to cache String if
	static private String [] text_stringCacheArray;
	
	//*** Vars to use when using multiple text packs in arrays
	//*** Used when GLLibConfig.text_useMultipleTextPacks is true
	
	// Strings used in the String Pool
    private static String[] s_text_strPool_strings;
	
	// String IDs used in the String Pool
    private static int[] s_text_strPool_stringIds;
	
	// Positions of strings used in the String Pool
    private static byte[] s_text_strPool_stringPoolPos;
	
	// The current String Pool pointer
    private static int s_text_strPool_pointer;
	
	//array to store map between textPack ID and text_array index
	static private int[] text_multiple_array_map;

	//arrays to store the multiple text packs in
	static private byte[][] text_multiple_arrays;

	//number of strings in this pack array
	static int[] text_multiple_nbStrings;

	// offset of the string in the text arrays
	static private int[][] text_multiple_arrayOffsets;

	// array to cache String if using casched strings
	static private String[][] text_multiple_stringCacheArrays;


	static private String StrEN = "EN";
	static private String StrDE = "DE";
	static private String StrFR = "FR";
	static private String StrIT = "IT";
	static private String StrES = "ES";
	static private String StrBR = "BR";
	static private String StrPT = "PT";
	static private String StrJP = "JP";
	static private String StrCN = "CN";
	static private String StrKR = "KR";
	static private String StrRU = "RU";
	static private String StrTR = "TR";
	static private String StrPL = "PL";
	static private String StrCZ = "CZ";
	static private String StrNL = "NL";
	
	/// Current recordstore handler. Null if none is opened
	private static RecordStore		s_rs;

	/// Used to store the binary data loaded from rms
	private static byte[]			s_rms_buffer;


	/// Stores the vendor name for shared rms access
	private static String			s_rms_vendor;

	/// Stores the midlet name for shared rms access
	private static String			s_rms_midletName;
	
	/// Maximum number of events
	static final int PROFILER_MAX_EVENTS = 200;

	/// Name of events
	private static String[] s_profiler_eventNames;

	/// Beginning time stamp of events
	private static long[]	s_profiler_eventBegins;

	/// Ending time stamp of events
	private static long[]	s_profiler_eventEnds;

	/// Depths for events
	private static short[]	s_profiler_eventDepths;

	/// Current stack for events
	private static short[]	s_profiler_eventStack;

	/// Current counter for events
	private static int		s_profiler_eventCount;

	/// Current stack for events
	private static int		s_profiler_eventStackIndex;

	/// Recording flag
	private static boolean	s_profiler_recording;

	/// Emulator supports begin/end event (to prevent flooding emulator log window if not supported)
	private static boolean	s_profiler_emulator;
	
	// FANDOC (ALL)
	public static boolean s_tProf_isProfilerEnabled;
	public static int s_tProf_maxSlots;
    public static long[][] s_tProf_profilerPool;
    public static String[] s_tProf_profilerNames;
    public static int s_tProf_activeSlots;
    public static int s_tProf_yDisplay;
    public static int s_tProf_lineHeight;
    public static int s_tProf_liveTextColor;
    public static boolean s_tProf_isScrollDown;
    public static boolean s_tProf_updateScroll;
    public static long s_tProf_scrollStartTime;
    public static long s_tProf_scrollTimer;
    public static boolean s_tProf_isIndicatorEnabled;
    public static boolean s_tProf_isDefaultProfilingEnabled;
    public static long s_tProf_keyHeldTimer;
    public static long s_tProf_keyHeldTime;
    public static boolean s_tProf_isDrawReport;
    public static final int TIME_PROF_NAME = 0;
    public static final int TIME_PROF_TOTAL_TIME = 1;
    public static final int TIME_PROF_COUNT = 2;
    public static final int TIME_PROF_CUR_FRAME_COUNT = 3;
    public static final int TIME_PROF_LAST_FRAME_COUNT = 4;
    public static final int TIME_PROF_START_TIME = 5;
    public static final int TIME_PROF_CUR_FRAME_TIME = 6;
    public static final int TIME_PROF_MIN_TIME = 7;
    public static final int TIME_PROF_MAX_TIME = 8;
    public static final int TIME_PROF_AVG_TIME = 9;
    public static final int TIME_PROF_LAST_TIME = 10;
    public static final int TIME_PROF_NUM_FRAME_COUNT = 11;
    public static final int TIME_PROF_MIN_EXEC_TIME = 12;
    public static final int TIME_PROF_MAX_EXEC_TIME = 13;
    public static final int TIME_PROF_FRAMEAVG_TIME = 14;
    public static final int TIME_PROF_TOTAL_ATTRIBUTES = 15;    
	
	//--------------------------------------------------------------------------------------------------------------------
	/// Draw Alpha Primitives (for now only Rect, later maybe we can add Triangles and Arcs)
	///
	/// See:
	/// 	GLLibConfig.alphaRectBufferSize
	/// 	GLLibConfig.alphaRectUseImage
	//--------------------------------------------------------------------------------------------------------------------
	
	// Buffer
	private static int   s_alphaRectCurrentARGB;
	private static int[] s_alphaRectARGBData;
	private static Image s_alphaRectImage;
	
	//-------------------------------------------------------------------------------------------------
	///!name Auxilary Configuration Constants
	//!{
	/// Determines if a screen buffer should be used.
	final static boolean pfx_usingScreenBuffer		= GLLibConfig.pfx_useScreenBuffer &&
													  (
													  	GLLibConfig.pfx_useFullScreenEffectBlur ||
													    GLLibConfig.pfx_useFullScreenEffectBlend ||
													    GLLibConfig.pfx_useFullScreenEffectAdditive ||
													    GLLibConfig.pfx_useFullScreenEffectSubtractive ||
													    GLLibConfig.pfx_useFullScreenEffectMultiplicative ||
													    GLLibConfig.pfx_useEffectGlow ||
													    GLLibConfig.pfx_useSpriteEffectAdditive ||
													    GLLibConfig.pfx_useSpriteEffectMultiplicative
													  );

	/// Determines if any sprite effect is enabled.
	final static boolean pfx_useSpriteEffects		= GLLibConfig.pfx_useSpriteEffectAdditive ||
											 		  GLLibConfig.pfx_useSpriteEffectMultiplicative ||
													  GLLibConfig.pfx_useSpriteEffectGrayscale ||
													  GLLibConfig.pfx_useSpriteEffectShine ||
													  GLLibConfig.pfx_useSpriteEffectBlend ||
													  GLLibConfig.pfx_useSpriteEffectScale;
	//!}
	//------------------------------------------------------------------------------------------------
	
	public static boolean      s_PFX_initializd 	= false;
	public static int 			s_PFX_type   		= 0;
	public static int[][]      s_PFX_params 		= null;

	/// Set by GLLib.PFX_ProcessSpriteEffects to indicate how the returned buffer should be blit if it exists.
	static boolean      		s_PFX_hasAlpha;
	/// Set by GLLib.PFX_ProcessSpriteEffects to indicate how the returned buffer should be blit if it exists.
	static int					s_PFX_sizeX;
	/// Set by GLLib.PFX_ProcessSpriteEffects to indicate how the returned buffer should be blit if it exists.
	static int          		s_PFX_sizeY;

	/// Special image buffer for specific effects (additive, multiplicative, FS blur, FS alpha)
	public static Image 		s_PFX_screenBuffer  = null;
	public static Graphics 	s_PFX_screenBufferG = null;
    private static Image s_PFX_customBuffer;
	
	/// Global control vars to set if need to use screen buffer.
	private static int 			s_PFX_enableScreenBuffer          = 0;
	public static int 			s_PFX_enableScreenBufferThisFrame = 0;

	/// Used to indicate when we do not need to render the scene since it is already buffered
	private static boolean      s_PFX_screenIsBuffered = false;

	/// Full-Screen Effects Window
	private static int          s_PFX_windowX;
	private static int          s_PFX_windowY;
	private static int          s_PFX_windowWidth;
	private static int          s_PFX_windowHeight;

	private static int          s_PFX_timer;
	
	// FANDOC ALL OF THEM
    public static int s_pointerState;
    public static int s_pointerX;
    public static int s_pointerY;
    public static int s_prevPointerX;
    public static int s_prevPointerY;
    private static int s_tmpPrevPointerX;
    private static int s_tmpPrevPointerY;
    private static boolean s_isPointerPressedSystem;
    private static boolean s_isPointerReleasedSystem;
    private static boolean s_isPointerDraggedSystem;
    public static final int POINTER_STATE_IDLE = 0;
    public static final int POINTER_STATE_PRESSED = 1;
    public static final int POINTER_STATE_RELEASED = 2;
    public static final int POINTER_STATE_DRAG = 3;
    public static final int POINTER_STATE_DOWN = 4;
    public static int s_currentPointer;
    public static int[] s_pointerX_multi;
    public static int[] s_pointerY_multi;
    public static int[] s_prevPointerX_multi;
    public static int[] s_prevPointerY_multi;
    public static int[] s_pointerState_multi;
    private static int[] s_tmpPrevPointerX_multi;
    private static int[] s_tmpPrevPointerY_multi;
    private static boolean[] s_isPointerPressedSystem_multi;
    private static boolean[] s_isPointerReleasedSystem_multi;
    private static boolean[] s_isPointerDraggedSystem_multi;
	
	//--------------------------------------------------------------------------------------------------------------------
	/// Function to be implemented in every game.
	/// This is where you put the code of your game. This function will be called once per frame,
	/// You have to do the game Logic/Ai and Painting from whitin.
	/// This function is called from the paint call of this canvas.
	//--------------------------------------------------------------------------------------------------------------------
    abstract void Game_update() throws Exception;
    
    // PDF
    public void Game_Run() throws Exception {}
    
	//--------------------------------------------------------------------------------------------------------------------
	/// Constructor.
	/// The constructor, will keep reference to the application and display, it will also setup its display
	/// This call wont start the engine of the game, you need to call init to start the game engine.
	///!param application Reference on the application (midlet, IApplication, etc...).
	///!param display Reference on the display.
	/// \sa init
	//--------------------------------------------------------------------------------------------------------------------
    public GLLib(Object application, Object display) {
    	m_imgBackBuffer = null;
    	m_gBackBuffer = null;
    	
        Dbg("GLLib.constructor");
        
        s_gllib_instance = this;
        
        // set uninit state
        s_game_state = -1;
        
        // Block paint call, until init is done.
        s_game_isInPaint     = true;
        
        // set reference to the application
        s_application = (javax.microedition.midlet.MIDlet)application;
        
        // set the display object
        s_display = (Display)display;
        
        this.SetupDisplay();
        
        SetupDefaultKey();
        s_game_frameDTTimer = System.currentTimeMillis();
        m_frameCoheranceTimer = s_game_frameDTTimer;
    }
    
	//--------------------------------------------------------------------------------------------------------------------
	/// Initialize and start the game engine.
	/// Allocate basic game variable/structure, launch game thread.
	//--------------------------------------------------------------------------------------------------------------------
    protected void Init() {
        Dbg("GLLib.init");
        
        if (s_game_state >= 0) {
            return;
        }
        
        // set screen width and height based on configuration file
        s_screenWidth = GLLibConfig.screenWidth;
        s_screenHeight = GLLibConfig.screenHeight;
        
        // HERE FOR COMPATIBILITY PURPOSES
        int s_nbKey = 20;
        
        // allocate key buffer
        if (GLLibConfig.useKeyAccumulation)
        {
        	s_keyState         = new byte[s_nbKey];
        	s_keyStateRT     = new byte[s_nbKey];
        }
        
        // initialize touchscreen pointer
        if (GLLibConfig.use_touchScreen)
        {
        	Pointer_Init();
        }
        
        //init crc32
        if (
            GLLibConfig.sprite_useSingleImageForAllModules ||
            GLLibConfig.pfx_enableFrameCaching ||
            GLLibConfig.pfx_enableModuleCaching
        ) {
            InitCrcTable();
        }
        
        if (GLLibConfig.useSoftwareDoubleBuffer || GLLibConfig.landscape_useRotateBuffer) {
			if ((m_imgBackBuffer != null) && (m_gBackBuffer != null))
				return;
			// create and allocate the software double buffer
			if (GLLibConfig.useSoftwareDoubleBufferLarge) {
				// get the larger dimension and use that for the buffer
				int size = ((getWidth()) > (getHeight()) ? (getWidth())
						: (getHeight()));
				m_imgBackBuffer = Image.createImage(size, size);
			}
            else if (GLLibConfig.landscape_useRotateBuffer) {
                GLLib.m_imgBackBuffer = Image.createImage(GLLib.s_screenWidth, GLLib.s_screenHeight);
            }
            else {
                GLLib.m_imgBackBuffer = Image.createImage(this.getWidth(), this.getHeight());
            }

			m_gBackBuffer = m_imgBackBuffer.getGraphics();
		}
		
		// init math random number generator
        Math_RandSetSeed(System.currentTimeMillis());
		
		// set game state to init
        s_game_state = 0;
		
		// if (GLLibConfig.exitOnFailedAssert && s_configErrorOccured)
        // {
        // Dbg("!!!!!        GLLibConfig Assert Failed: Exiting!");;
        // Quit();
        // }
		
		// launch game
        if (GLLibConfig.useCallSerially) 
		{
			if (s_display != null)
			{
				// start the callSerially callback
				s_display.callSerially(this);
			}
			else
			{
				Dbg("Init: useCallSerially is TRUE but the Display is NULL during Init()! Please start the callback manually!");;
			}
        }
        else 
		{
            new Thread(this).start();
        }
    }
    
    protected Image GetSoftwareDoubleBuffer() {
        if (GLLibConfig.useSoftwareDoubleBuffer) {
            return m_imgBackBuffer;
        }
        return null;
    }
    
    protected Graphics GetSoftwareDoubleBufferGraphics() {
        if (GLLibConfig.useSoftwareDoubleBuffer) {
            return m_gBackBuffer;
        }
        return null;
    }

	// --------------------------------------------------------------------------------------------------------------------
	// / Quit game engine, free all memory and object.
	// / This function will be called automaticaly at the end of the game loop.
	// --------------------------------------------------------------------------------------------------------------------
    protected void UnInit() {
        Dbg("GLLib.deInit");
		
		// deallocate key buffer
        if (GLLibConfig.useKeyAccumulation) {
            s_keyState = null;
            s_keyStateRT = null;
        }
		
		// deallocate double buffer if neededs
        if (GLLibConfig.useSoftwareDoubleBuffer) {
			// create and allocate the software double buffer
            m_imgBackBuffer = null;
            m_gBackBuffer = null;
        }
		
		// deallocate mime buffer
        MIME_type = null;
		
		Game_KeyClearKeyCode();
        Gc();
    }

	// --------------------------------------------------------------------------------------------------------------------
	// / Pause the game engine. Can be called by the Midlet, GLLib.hideNotify or
	// the game itself.
	// / \sa GLLib.hideNotify
	// --------------------------------------------------------------------------------------------------------------------
    protected void Pause() {
		// Uncomment for newer pause (used in every lib except this one)
        //Dbg("GLLib.pause");

        //if (!s_game_isPaused) {
        //    s_game_isPaused = true;
		//
		//	Dbg("GLLib.Pausing");
		//
        //    GLLibPlayer.Snd_PauseNotify();
        //}
        s_game_isPaused = true;
        Dbg("GLLib.pause");
        if (GLLibConfig.sound_useStopSoundsOnInterrupt) {
            try {
                GLLibPlayer.Snd_StopAllSounds();
                GLLibPlayer.Snd_ForceExecOnThreadOnGamePause();
            }
            catch (final Exception ex) {}
        }
    }
    
	//------------------------------------------------------------------------------
    //Resume the game engine. Can be called by the Midlet or GLLib.showNotify.
    //If the game was not in pause state, nothing happens.
    //\sa GLLib.showNotify
    //------------------------------------------------------------------------------
    protected void Resume() {
        Dbg("GLLib.resume");
        if (s_game_isPaused) {
            long time = System.currentTimeMillis();
            s_game_timeWhenFrameStart = time;
            s_game_frameDTTimer = time;
            this.m_frameCoheranceTimer = time;
			
            s_game_isPaused = false;
			
            this.SetupDisplay();
			
            s_game_interruptNotify = true;
			
            this.repaint();
            ResetKey();
        }
    }
    
    //------------------------------------------------------------------------------
    //Override of Canvas.hideNotify().
    //Standard devices will call this function when the game is interrupted.
    //\sa GLLib.pause
    //------------------------------------------------------------------------------
    public void hideNotify() {
        this.Pause();
    }
    
	//------------------------------------------------------------------------------
	//Override of Canvas.showNotify().
    //Standard devices will call this function when the game is made visible on the display.
    //\sa GLLib.resume
    //------------------------------------------------------------------------------
    public void showNotify() {
        this.Resume();
    }
    
	//------------------------------------------------------------------------------
	//Called when the drawable area has been changed
	//------------------------------------------------------------------------------
	public void sizeChanged(int w, int h)
	{
		if (!GLLibConfig.landscape_useRotatedModules)
		{
			s_screenWidth = w;
			s_screenHeight = h;
		}
	}

	//------------------------------------------------------------------------------
    //Setup the display. Does different thing denpending of the device. <br>
    //For MIDP20 it will setup the display to this instance of GLLib and put the game in fullscreen.<br>
    //For NOLIA UI it will setup the display to this instance of GLLib and set the command listener to null.<br>
    //etc...
    //------------------------------------------------------------------------------
    protected void SetupDisplay() {
        Dbg("GLLib.SetupDisplay");
		
		if (s_display != null) {
			if (s_display.getCurrent() != this) {
				s_display.setCurrent(this);
			}
		}
		
        if (!GLLibConfig.MIDP2forceNonFullScreen) {
            this.setFullScreenMode(true);
        }
    }
    
	//--------------------------------------------------------------------------------------------------------------------
	/// Setup the default key association for this device.
	/// in default key configuration, key2=up, key8=down, key4=left, key6=right and key5=fire<br>
	/// if you want to seperate those association, you need to reset the key configuration (Game_KeyClearKeyCode)<br>
	/// and use Game_keySetKeyCode so set your key code association
	///!see Game_keySetKeyCode
	///!see Game_keyClearKeyCode
	//--------------------------------------------------------------------------------------------------------------------
    protected static void SetupDefaultKey () 
	{
		// reset all key association
        Game_KeyClearKeyCode();
		
		// set default key
		// here is use Hashtable.put instead of Game_keySetKeyCode(..) in order to save some byte code
        standardKeyTable.put(new Integer(48), new Integer(6));
        standardKeyTable.put(new Integer(49), new Integer(7));
        standardKeyTable.put(new Integer(50), new Integer(1));
        standardKeyTable.put(new Integer(51), new Integer(9));
        standardKeyTable.put(new Integer(52), new Integer(3));
        standardKeyTable.put(new Integer(53), new Integer(5));
        standardKeyTable.put(new Integer(54), new Integer(4));
        standardKeyTable.put(new Integer(55), new Integer(13));
        standardKeyTable.put(new Integer(56), new Integer(2));
        standardKeyTable.put(new Integer(57), new Integer(15));
        standardKeyTable.put(new Integer(35), new Integer(17));
        standardKeyTable.put(new Integer(42), new Integer(16));
        if (GLLibConfig.softkeyOKOnLeft) {
            standardKeyTable.put(new Integer(GLLibConfig.keycodeLeftSoftkey), new Integer(18));
            standardKeyTable.put(new Integer(GLLibConfig.keycodeRightSoftkey), new Integer(19));
        }
        else {
            standardKeyTable.put(new Integer(GLLibConfig.keycodeLeftSoftkey), new Integer(19));
            standardKeyTable.put(new Integer(GLLibConfig.keycodeRightSoftkey), new Integer(18));
        }
        if (GLLibConfig.useVolumeKeys) {
            GLLib.standardKeyTable.put(new Integer(GLLibConfig.keycodeVolumeUp), new Integer(22));
            GLLib.standardKeyTable.put(new Integer(GLLibConfig.keycodeVolumeDown), new Integer(23));
        }
        gameActionKeyTable.put(new Integer(GLLibConfig.keycodeFire), new Integer(5));
        gameActionKeyTable.put(new Integer(GLLibConfig.keycodeUp), new Integer(1));
        gameActionKeyTable.put(new Integer(GLLibConfig.keycodeDown), new Integer(2));
        gameActionKeyTable.put(new Integer(GLLibConfig.keycodeLeft), new Integer(3));
        gameActionKeyTable.put(new Integer(GLLibConfig.keycodeRight), new Integer(4));
    }
    
	//--------------------------------------------------------------------------------------------------------------------
	/// Request to quit the game engine.
	/// When the user select exit/quit (or for any other reason the request quit a game) you should use this function.
	//--------------------------------------------------------------------------------------------------------------------
    protected void Quit() {
        Dbg("GLLib.quit");
        s_game_state = -1;
    }
    
	//--------------------------------------------------------------------------------------------------------------------
	/// Game engine main loop/thread. Override of Runnable.run.
	///!note The game should not call this function, it will be called automaticaly by the thread. The game code has to go into the abstract function GLLib.Game_update.
	/// \sa GLLib.Game_update
	//--------------------------------------------------------------------------------------------------------------------
    public void run() {
        if (!GLLibConfig.useCallSerially) {
            Dbg("run");
        }
		// set a general try ... catch to avoid many small ones
        try {
            if (!GLLibConfig.useCallSerially) {
                this.SetupDisplay();
            }
			// unblock paint call
            s_game_isInPaint = false;
			// main loop
            while (s_game_state >= 0) {
                if (!s_game_isPaused) {
                    this.repaint();
                    if (GLLibConfig.useServiceRepaints) {
                        this.serviceRepaints();
                    }
					// call game specific run code
                    this.Game_Run();
					s_game_interruptNotify = false;
					// Prevent bug, when the clock skip backward after an
					// interrupt.
                    long curTime = System.currentTimeMillis();
                    m_frameCoheranceTimer = Math.min(m_frameCoheranceTimer, curTime);
                                       if (GLLibConfig.allowCustomSleepTime && GLLib.m_customSleepTime >= 0) {
                        if (GLLib.m_customSleepTime == 0) {
                            Thread.yield();
                        }
                        else {
                            Thread.sleep(GLLib.m_customSleepTime);
                        }
                    }
                    else if (GLLibConfig.useSleepInsteadOfYield) {
                        Thread.sleep(Math.max(1L, GLLib.m_FPSLimiter - (curTime - this.m_frameCoheranceTimer)));
                    }
                    else {
                        while (curTime - m_frameCoheranceTimer < m_FPSLimiter) {
                            Thread.yield();
                            curTime = System.currentTimeMillis();
                            m_frameCoheranceTimer = Math.min(m_frameCoheranceTimer, curTime);
                        }
                    }
                    m_frameCoheranceTimer = System.currentTimeMillis();
                }
                else {
                    m_frameCoheranceTimer = Math.min(m_frameCoheranceTimer, System.currentTimeMillis());
                    if (GLLibConfig.useSleepInsteadOfYield) {
                        try {
                            Thread.sleep(1L);
                        }
                        catch (final Exception e2) {}
                    }
                    else {
                        Thread.yield();
                    }
                }
                if (GLLibConfig.useCallSerially) {
                    s_display.callSerially((Runnable)this);
                    return;
                }
            }
        }
        catch (final Exception e2) {
            Dbg("!!FATAL ERROR!! in cGame.run()." + e2);
            e2.printStackTrace();
            s_game_state = -1;
        }
        Dbg("Quitting main loop");
        this.UnInit();
        if (!GLLibConfig.disableNotifyDestroyed) {
            s_application.notifyDestroyed();
        }
    }
    
    public void paint(final Graphics _g) {
        this.Game_Paint(_g);
    }
    
    private void Game_Paint(final Graphics _g) {
        if (GLLibConfig.useFakeInterruptHandling) {
            final long elapsedTime = System.currentTimeMillis() - s_game_lastFrameTime;
            s_game_lastFrameTime = System.currentTimeMillis();
            if (elapsedTime > GLLibConfig.FakeInterruptThreshold && s_game_lastFrameTime != 0L) {
                this.Pause();
                this.Resume();
            }
        }
        if (s_game_isPaused || s_game_isInPaint) {
            return;
        }
        s_game_isInPaint = true;
        this.UpdateKeypad();
        s_game_timeWhenFrameStart = System.currentTimeMillis();
        if (GLLibConfig.useFrameDT) {
            s_game_frameDT = (int)(s_game_timeWhenFrameStart - s_game_frameDTTimer);
            if (s_game_frameDT < 0) {
                s_game_frameDT = 0;
            }
            if (s_game_frameDT > 1000) {
                s_game_frameDT = 1000;
            }
            s_game_frameDTTimer = s_game_timeWhenFrameStart;
            s_game_totalExecutionTime += s_game_frameDT;
            s_game_FPSAverage = 100000 * s_game_currentFrameNB / (s_game_totalExecutionTime + 1);
        }
        ++s_game_currentFrameNB;
        try {
            if (GLLibConfig.useSoftwareDoubleBuffer) {
                g = (s_lastPaintGraphics = m_gBackBuffer);
                this.Game_update();
                _g.drawImage(m_imgBackBuffer, 0, 0, 20);
            }
            else {
                s_lastPaintGraphics = _g;
                g = _g;
                this.Game_update();
            }
        }
        catch (final Exception e) {
            Dbg("!!FATAL ERROR!! in Game_paint()." + e);
            e.printStackTrace();
            s_game_state = -1;
        }
        if (GLLibConfig.lowMemoryLimit > 0 && Runtime.getRuntime().freeMemory() < GLLibConfig.lowMemoryLimit) {
            System.gc();
        }
        s_game_interruptNotify = false;
        s_game_isInPaint = false;
    }
  
    
    protected void keyPressed(final int keyCode) {
        if (GLLibConfig.useKeyAccumulation) {
            s_keyLastKeyPressUntranslatedCode = keyCode;
            final byte i = this.Game_TranslateKeyCode(keyCode);
            if (s_keyStateRT[i] > 0) {
                return;
            }
            if (s_keyStateRT[i] < 0) {
                s_keyStateRT[i] = 0;
            }
            if (s_keyStateRT[i] < 126) {
                final byte b = i;
                ++s_keyStateRT[b];
            }
        }
        else {
            if (GLLibConfig.useBugFixMultipleKeyPressed) {
                if (m_last_key_pressed != keyCode && m_last_key_pressed != -9999) {
                    this.keyReleased(m_last_key_pressed);
                }
                m_last_key_pressed = keyCode;
            }
            final int keyFlag = 1 << this.Game_TranslateKeyCode(keyCode);
            m_current_keys_pressed |= keyFlag;
            m_current_keys_state |= keyFlag;
        }
    }
    
    protected void keyReleased(final int keyCode) {
        if (GLLibConfig.useKeyAccumulation) {
            final byte i = this.Game_TranslateKeyCode(keyCode);
            if (s_keyStateRT[i] > 0) {
                final byte b = i;
                s_keyStateRT[b] *= -1;
            }
        }
        else {
            if (GLLibConfig.useBugFixMultipleKeyPressed && keyCode == m_last_key_pressed) {
                m_last_key_pressed = -9999;
            }
            final int keyFlag = 1 << this.Game_TranslateKeyCode(keyCode);
            m_current_keys_released |= keyFlag;
            m_current_keys_state &= ~keyFlag;
        }
    }
    
    private void UpdateKeypad() {
        if (GLLibConfig.useKeyAccumulation) {
            s_game_keyEventIndex = -1;
            s_game_keyJustPressed = -1;
            for (int i = 0; i < 20; ++i) {
                s_keyState[i] = s_keyStateRT[i];
                if (s_keyStateRT[i] != 0) {
                    s_game_keyEventIndex = i;
                    if (s_keyStateRT[i] < 0) {
                        s_keyStateRT[i] = 0;
                    }
                    else if (s_keyStateRT[i] < 126) {
                        if (s_keyStateRT[i] == 1) {
                            s_game_keyJustPressed = i;
                            s_game_keyPressedTime = s_game_timeWhenFrameStart;
                        }
                        final int n = i;
                        ++s_keyStateRT[n];
                        if (i >= 18) {
                            final byte[] s_keyStateRT2 = s_keyStateRT;
                            final int n2 = i;
                            s_keyStateRT2[n2] *= -1;
                        }
                    }
                }
            }
        }
        else {
            m_keys_pressed = m_current_keys_pressed;
            m_keys_released = m_current_keys_released;
            m_keys_state = m_current_keys_state;
            m_current_keys_pressed = 0;
            m_current_keys_released = 0;
            s_game_keyPressedTime = s_game_timeWhenFrameStart;
        }
    }
    
    public static void Game_KeyClearKeyCode() {
        gameActionKeyTable = new Hashtable();
        standardKeyTable = new Hashtable();
    }
    
    public static void Game_KeySetKeyCode(final boolean gameAction, final int keyCode, final int key) {
        Hashtable hashtable = null;
        final Integer ikey = new Integer(keyCode);
        if (gameAction) {
            hashtable = gameActionKeyTable;
        }
        else {
            hashtable = standardKeyTable;
        }
        final Integer oldAssignation = (Integer)hashtable.get(ikey);
        if (oldAssignation != null) {
            hashtable.remove(ikey);
        }
        hashtable.put(ikey, new Integer(key));
    }
    
    private byte Game_TranslateKeyCode(int keyCode) {
        if (GLLibConfig.useAbsoluteValueOfKeyCode && keyCode < 0) {
            keyCode *= -1;
        }
        final Integer key = new Integer(keyCode);
        Integer code = (Integer)standardKeyTable.get(key);
        if (code != null) {
            return code.byteValue();
        }
        code = (Integer)gameActionKeyTable.get(key);
        if (code != null) {
            return code.byteValue();
        }
        return 0;
    }
    
    public static void ResetKey() {
        if (GLLibConfig.useKeyAccumulation) {
            if (s_keyState != null && s_keyStateRT != null) {
                for (int i = 0; i < 20; ++i) {
                    s_keyState[i] = 0;
                    s_keyStateRT[i] = 0;
                }
            }
        }
        else {
            m_keys_pressed = 0;
            m_keys_released = 0;
            m_keys_state = 0;
            m_current_keys_state = 0;
            m_current_keys_pressed = 0;
            m_current_keys_released = 0;
        }
    }
    
    public static void ResetAKey(final int keyFlag) {
        if (GLLibConfig.useKeyAccumulation) {
            s_keyState[keyFlag] = 0;
            s_keyStateRT[keyFlag] = 0;
        }
        else if ((m_keys_state & 1 << keyFlag) != 0x0) {
            m_keys_pressed = 0;
            m_keys_released = 0;
            m_keys_state = 0;
            m_current_keys_state = 0;
            m_current_keys_pressed = 0;
            m_current_keys_released = 0;
        }
    }
    
    public static int IsAnyKeyDown() {
        if (GLLibConfig.useKeyAccumulation) {
            for (int i = 0; i < 20; ++i) {
                if (s_keyState[i] > 0) {
                    return i;
                }
            }
            return -1;
        }
        for (int i = 0; i < 20; ++i) {
            if ((m_keys_state & 1 << i) != 0x0) {
                return i;
            }
        }
        return -1;
    }
    
    public static boolean IsKeyDown(final int keyFlag) {
        if (GLLibConfig.useKeyAccumulation) {
            return s_keyState[keyFlag] > 0;
        }
        return (m_keys_state & 1 << keyFlag) != 0x0;
    }
    
    public static boolean IsKeyUp(final int keyFlag) {
        if (GLLibConfig.useKeyAccumulation) {
            return s_keyState[keyFlag] <= 0;
        }
        return (m_keys_state & 1 << keyFlag) == 0x0;
    }
    
    public static int WasAnyKeyPressed() {
        if (GLLibConfig.useKeyAccumulation) {
            for (int i = 0; i < 20; ++i) {
                if (s_keyState[i] == 1) {
                    return i;
                }
            }
            return -1;
        }
        if (m_keys_pressed == 0) {
            return -1;
        }
        for (int i = 0; i < 20; ++i) {
            if ((m_keys_pressed & 1 << i) != 0x0) {
                return i;
            }
        }
        return -1;
    }
    
    public static int WasAnyKeyReleased() {
        if (GLLibConfig.useKeyAccumulation) {
            for (int i = 0; i < 20; ++i) {
                if (s_keyState[i] < 0) {
                    return i;
                }
            }
            return -1;
        }
        if (m_keys_released == 0) {
            return -1;
        }
        for (int i = 0; i < 20; ++i) {
            if ((m_keys_released & 1 << i) != 0x0) {
                return i;
            }
        }
        return -1;
    }
    
    public static boolean WasKeyPressed(final int keyFlag) {
        if (GLLibConfig.useKeyAccumulation) {
            return s_keyState[keyFlag] == 1;
        }
        return (m_keys_pressed & 1 << keyFlag) != 0x0;
    }
    
    public static boolean WasKeyReleased(final int keyFlag) {
        if (GLLibConfig.useKeyAccumulation) {
            return s_keyState[keyFlag] < 0;
        }
        return (m_keys_released & 1 << keyFlag) != 0x0;
    }
    
    static void Dbg(final String log) {
        System.out.println(log);
    }
    
    static void Assert(final boolean test, final String errMessage) {
        if (!test) {
            Dbg("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            Dbg("ERROR . " + errMessage);
            Dbg("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
            new Throwable().printStackTrace();
        }
    }
    
    static void Warning(final String message) {
        Dbg("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        Dbg("WARNING . " + message);
        Dbg("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
    }
    
    static void Print(final String log) {
        System.out.print(log);
    }
    
    static void Math_Init(final String packName, final int cos, final int sqrt) throws Exception {
        if (packName == null) {
            Assert(false, "Math_Init.packName is null");
        }
        Pack_Open(packName);
        if (cos >= 0) {
            s_math_cosTable = (int[])Pack_ReadArray(cos);
        }
        else {
            s_math_cosTable = null;
        }
        if (sqrt >= 0) {
            s_math_sqrtTable = (int[])Pack_ReadArray(sqrt);
        }
        else {
            s_math_sqrtTable = null;
        }
        Pack_Close();
    }
    
    static void Math_Quit() {
        s_math_cosTable = null;
        s_math_sqrtTable = null;
        s_math_random = null;
        s_math_aTanTable = null;
    }
    
    static int Math_FixedPointAdjust(final int a) {
        if (GLLibConfig.math_fixedPointBase > GLLibConfig.math_angleFixedPointBase) {
            return a << GLLibConfig.math_fixedPointBase - GLLibConfig.math_angleFixedPointBase;
        }
        if (GLLibConfig.math_fixedPointBase < GLLibConfig.math_angleFixedPointBase) {
            return a >> GLLibConfig.math_angleFixedPointBase - GLLibConfig.math_fixedPointBase;
        }
        return a;
    }
    
    static int Math_IntToFixedPoint(final int a) {
        return a << GLLibConfig.math_fixedPointBase;
    }
    
    static int Math_FixedPointToInt(final int a) {
        return a + (s_math_F_1 >> 1) >> GLLibConfig.math_fixedPointBase;
    }
    
    static int Math_Div10(final int a) {
        return a * 6554 >> 16 - GLLibConfig.math_fixedPointBase;
    }
    
    static int Math_Log2(final int a) {
        if (a < 0) {
            Assert(false, "Math_Log2.value is negative");
        }
        int r;
        for (r = 0; a >> r > 1; ++r) {}
        return r;
    }
    
    static boolean Math_SameSign(final int a, final int b) {
        return (a ^ b) >= 0;
    }
    
    static int Math_Det(final int x1, final int y1, final int x2, final int y2) {
        return x1 * y2 - y1 * x2;
    }
    
    static int Math_DotProduct(final int x1, final int y1, final int x2, final int y2) {
        return x1 * x2 + y1 * y2;
    }
    
    static int Math_NormPow(final int x1, final int y1) {
        return x1 * x1 + y1 * y1;
    }
    
    static int Math_Norm(final int x, final int y, final int iter) {
        final int R = x * x + y * y;
        int x_0 = 1;
        for (int i = 0; i < iter; ++i) {
            x_0 = x_0 + R / x_0 >> 1;
        }
        return x_0;
    }
    
    static final void Math_RandSetSeed(final long seed) {
        if (s_math_random == null) {
            s_math_random = new Random(seed);
        }
        else {
            s_math_random.setSeed(seed);
        }
    }
    
    static int Math_Rand(final int a, final int b) {
        if (s_math_random == null) {
            Assert(false, "Math_Rand.GLLib mut be initialised prior to using this function");
        }
        if (a > b) {
            Assert(false, "Math_Rand.a must be <= b");
        }
        if (b != a) {
            int rnd = s_math_random.nextInt();
            if (rnd < 0) {
                rnd *= -1;
            }
            return a + rnd % (b - a);
        }
        return b;
    }
    
    static final int Math_Rand() {
        if (s_math_random == null) {
            Assert(false, "Math_Rand.GLLib mut be initialised prior to using this function");
        }
        return s_math_random.nextInt();
    }
    
    static int Math_DegreeToFixedPointAngle(final int a) {
        return a * Math_AngleMUL / 360;
    }
    
    static int Math_FixedPointAngleToDegree(final int a) {
        return a * 360 >> GLLibConfig.math_angleFixedPointBase;
    }
    
    static int Math_Sin(final int a) {
        if (s_math_cosTable == null) {
            Assert(false, "!!ERROR!! Math_Sin.s_math_cosTable is null, call Math_Init first");
        }
        return Math_Cos(Math_Angle90 - a);
    }
    
    static int Math_Cos(int angle) {
        if (s_math_cosTable == null) {
            Assert(false, "!!ERROR!! Math_Cos.s_math_cosTable is null, call Math_Init first");
        }
        if (angle < 0) {
            angle *= -1;
        }
        angle &= Math_Angle360 - 1;
        if (angle <= Math_Angle90) {
            return s_math_cosTable[angle];
        }
        if (angle < Math_Angle180) {
            angle = Math_Angle180 - angle;
            return -s_math_cosTable[angle];
        }
        if (angle <= Math_Angle270) {
            angle -= Math_Angle180;
            return -s_math_cosTable[angle];
        }
        angle = Math_Angle360 - angle;
        return s_math_cosTable[angle];
    }
    
    static int Math_Tan(final int angle) {
        if (s_math_cosTable == null) {
            Assert(false, "!!ERROR!! Math_Tan.s_math_cosTable is null, call Math_Init first");
        }
        final int tan = Math_Cos(angle);
        if (tan == 0) {
            return Integer.MAX_VALUE;
        }
        return Math_IntToFixedPoint(Math_Sin(angle)) / tan;
    }
    
    private static int Math_AtanSlow(final int st, final int end, final int tang) {
        for (int i = st; i < end; ++i) {
            if (Math_Tan(i) <= tang && tang < Math_Tan(i + 1)) {
                return i;
            }
        }
        if (st == Math_Angle90 || end == Math_Angle90) {
            return Math_Angle90;
        }
        if (st == Math_Angle270 || end == Math_Angle270) {
            return Math_Angle270;
        }
        return 0;
    }
    
    static int Math_AtanSlow(final int dx, final int dy) {
        if (dx > 0) {
            if (dy > 0) {
                return Math_AtanSlow(0, Math_Angle90, dy * s_math_F_1 / dx);
            }
            if (dy == 0) {
                return 0;
            }
            return Math_AtanSlow(Math_Angle270, Math_Angle360, dy * s_math_F_1 / dx);
        }
        else if (dx == 0) {
            if (dy > 0) {
                return Math_Angle90;
            }
            if (dy == 0) {
                return 0;
            }
            return Math_Angle270;
        }
        else {
            if (dy > 0) {
                return Math_AtanSlow(Math_Angle90, Math_Angle180, dy * s_math_F_1 / dx);
            }
            if (dy == 0) {
                return Math_Angle180;
            }
            return Math_AtanSlow(Math_Angle180, Math_Angle270, dy * s_math_F_1 / dx);
        }
    }
    
    static int Math_Atan(int dx, int dy) {
        if (!GLLibConfig.math_AtanUseCacheTable) {
            return Math_AtanSlow(dx, dy);
        }
        if (s_math_aTanTable == null) {
            s_math_aTanTable = new int[s_math_F_1 + 1];
            for (int i = 0; i < s_math_F_1 + 1; ++i) {
                s_math_aTanTable[i] = Math_AtanSlow(s_math_F_1, i);
            }
        }
        if (dx == 0) {
            if (dy > 0) {
                return Math_Angle90;
            }
            if (dy == 0) {
                return 0;
            }
            return Math_Angle270;
        }
        else if (dx > 0) {
            if (dy >= 0) {
                if (dx >= dy) {
                    final int idx = dy * s_math_F_1 / dx;
                    return s_math_aTanTable[idx];
                }
                final int idx = dx * s_math_F_1 / dy;
                return Math_Angle90 - s_math_aTanTable[idx];
            }
            else {
                dy *= -1;
                if (dx >= dy) {
                    final int idx = dy * s_math_F_1 / dx;
                    return Math_Angle360 - s_math_aTanTable[idx];
                }
                final int idx = dx * s_math_F_1 / dy;
                return Math_Angle270 + s_math_aTanTable[idx];
            }
        }
        else {
            dx *= -1;
            if (dy >= 0) {
                if (dx >= dy) {
                    final int idx = dy * s_math_F_1 / dx;
                    return Math_Angle180 - s_math_aTanTable[idx];
                }
                final int idx = dx * s_math_F_1 / dy;
                return Math_Angle90 + s_math_aTanTable[idx];
            }
            else {
                dy *= -1;
                if (dx >= dy) {
                    final int idx = dy * s_math_F_1 / dx;
                    return Math_Angle180 + s_math_aTanTable[idx];
                }
                final int idx = dx * s_math_F_1 / dy;
                return Math_Angle270 - s_math_aTanTable[idx];
            }
        }
    }
    
    static int Math_Sqrt(final int x) {
        Assert(s_math_sqrtTable != null, "!!ERROR!! Math_sqrt.s_math_sqrtTable is null, call Math_Init first");
        if (x >= 65536) {
            if (x >= 16777216) {
                if (x >= 268435456) {
                    if (x >= 1073741824) {
                        return s_math_sqrtTable[x >> 24] << 8;
                    }
                    return s_math_sqrtTable[x >> 22] << 7;
                }
                else {
                    if (x >= 67108864) {
                        return s_math_sqrtTable[x >> 20] << 6;
                    }
                    return s_math_sqrtTable[x >> 18] << 5;
                }
            }
            else if (x >= 1048576) {
                if (x >= 4194304) {
                    return s_math_sqrtTable[x >> 16] << 4;
                }
                return s_math_sqrtTable[x >> 14] << 3;
            }
            else {
                if (x >= 262144) {
                    return s_math_sqrtTable[x >> 12] << 2;
                }
                return s_math_sqrtTable[x >> 10] << 1;
            }
        }
        else if (x >= 256) {
            if (x >= 4096) {
                if (x >= 16384) {
                    return s_math_sqrtTable[x >> 8];
                }
                return s_math_sqrtTable[x >> 6] >> 1;
            }
            else {
                if (x >= 1024) {
                    return s_math_sqrtTable[x >> 4] >> 2;
                }
                return s_math_sqrtTable[x >> 2] >> 3;
            }
        }
        else {
            if (x >= 0) {
                return s_math_sqrtTable[x] >> 4;
            }
            return 0;
        }
    }
    
    static int Math_Sqrt(long val) {
        long g = 0L;
        long b = 32768L;
        long bshft = 15L;
        do {
            final long temp = (g << 1) + b << (int)(bshft--);
            if (val >= temp) {
                g += b;
                val -= temp;
            }
        } while ((b >>= 1) > 0L);
        return (int)g;
    }
    
    static int Math_Sqrt_FixedPoint(final int val, int precisionLoop) {
        int r = val;
        int b = 1073741824 >> 16 - GLLibConfig.math_fixedPointBase;
        int q = 0;
        while (b >= 256 && precisionLoop-- > 0) {
            final int t = q + b;
            if (r >= t) {
                r -= t;
                q = t + b;
            }
            r <<= 1;
            b >>= 1;
        }
        q >>= 8;
        return q;
    }
    
    static boolean Math_RectIntersect(final int Ax0, final int Ay0, final int Ax1, final int Ay1, final int Bx0, final int By0, final int Bx1, final int By1) {
        if (Ax0 > Ax1) {
            Assert(false, "Math_RectIntersect. Ax0 is bigger than Ax1");
        }
        if (Ay0 > Ay1) {
            Assert(false, "Math_RectIntersect. Ay0 is bigger than Ay1");
        }
        if (Bx0 > Bx1) {
            Assert(false, "Math_RectIntersect. Bx0 is bigger than Bx1");
        }
        if (By0 > By1) {
            Assert(false, "Math_RectIntersect. By0 is bigger than By1");
        }
        return Ax1 >= Bx0 && Ax0 <= Bx1 && Ay1 >= By0 && Ay0 <= By1;
    }
    
    static int Math_SegmentIntersect(final int x1, final int y1, final int x2, final int y2, final int x3, final int y3, final int x4, final int y4) {
        final int Ax = x2 - x1;
        final int Bx = x3 - x4;
        int x1lo;
        int x1hi;
        if (Ax < 0) {
            x1lo = x2;
            x1hi = x1;
        }
        else {
            x1hi = x2;
            x1lo = x1;
        }
        if (Bx > 0) {
            if (x1hi < x4 || x3 < x1lo) {
                return 0;
            }
        }
        else if (x1hi < x3 || x4 < x1lo) {
            return 0;
        }
        final int Ay = y2 - y1;
        final int By = y3 - y4;
        int y1lo;
        int y1hi;
        if (Ay < 0) {
            y1lo = y2;
            y1hi = y1;
        }
        else {
            y1hi = y2;
            y1lo = y1;
        }
        if (By > 0) {
            if (y1hi < y4 || y3 < y1lo) {
                return 0;
            }
        }
        else if (y1hi < y3 || y4 < y1lo) {
            return 0;
        }
        final int Cx = x1 - x3;
        final int Cy = y1 - y3;
        final int d = By * Cx - Bx * Cy;
        final int f = Ay * Bx - Ax * By;
        if (f > 0) {
            if (d < 0 || d > f) {
                return 0;
            }
        }
        else if (d > 0 || d < f) {
            return 0;
        }
        final int e = Ax * Cy - Ay * Cx;
        if (f > 0) {
            if (e < 0 || e > f) {
                return 0;
            }
        }
        else if (e > 0 || e < f) {
            return 0;
        }
        if (f == 0) {
            return -1;
        }
        int num = d * Ax;
        int offset = Math_SameSign(num, f) ? (f >> 1) : (-f >> 1);
        s_Math_intersectX = x1 + (num + offset) / f;
        num = d * Ay;
        offset = (Math_SameSign(num, f) ? (f >> 1) : (-f >> 1));
        s_Math_intersectY = y1 + (num + offset) / f;
        return 1;
    }
    
    static int Math_DistPointLine(final int x0, final int y0, final int x1, final int y1, final int x2, final int y2) throws Exception {
        final int v0x = x1 - x0;
        final int v0y = y1 - y0;
        final int angle0 = Math_Atan(v0x, v0y);
        final int v1x = x2 - x0;
        final int v1y = y2 - y0;
        final int l1 = Math_Sqrt(Math_NormPow(v1x, v1y));
        final int angle2 = Math_Atan(v1x, v1y);
        final int angle3 = Math.abs(angle0 - angle2);
        final int dopp = l1 * Math_Sin(angle3);
        final int dadj = l1 * Math_Cos(angle3);
        s_Math_distPointLineX = dadj * Math_Cos(angle0);
        s_Math_distPointLineY = dadj * Math_Sin(angle0);
        return dopp;
    }
    
    static void Math_QuickSort(final int[] array) {
        Math_Q_Sort(array, 0, array.length - 1);
    }
    
    private static void Math_Q_Sort(final int[] array, int left, int right) {
        final int l_hold = left;
        final int r_hold = right;
        int pivot = array[left];
        while (left < right) {
            while (array[right] >= pivot && left < right) {
                --right;
            }
            if (left != right) {
                array[left] = array[right];
                ++left;
            }
            while (array[left] <= pivot && left < right) {
                ++left;
            }
            if (left != right) {
                array[right] = array[left];
                --right;
            }
        }
        array[left] = pivot;
        pivot = left;
        left = l_hold;
        right = r_hold;
        if (left < pivot) {
            Math_Q_Sort(array, left, pivot - 1);
        }
        if (right > pivot) {
            Math_Q_Sort(array, pivot + 1, right);
        }
    }
    
    static int[] Math_QuickSortIndices(final int[] data) {
        return Math_QuickSortIndices(data, 1, 0);
    }
    
    static int[] Math_QuickSortIndices(final int[] data, final int nbItemPerValue, final int itemNb) {
        Math_quickSortIndices_nbItemPerValue = nbItemPerValue;
        Math_quickSortIndices_itemNb = itemNb;
        Math_quickSortIndices_data = data;
        final int size = Math_quickSortIndices_data.length / Math_quickSortIndices_nbItemPerValue;
        if (Math_quickSortIndices_result != null && Math_quickSortIndices_result.length != size) {
            Math_quickSortIndices_result = null;
            Gc();
        }
        if (Math_quickSortIndices_result == null) {
            Math_quickSortIndices_result = new int[size];
        }
        for (int i = 0; i < size; ++i) {
            Math_quickSortIndices_result[i] = i;
        }
        Math_QuickSortIndices(0, size - 1);
        return Math_quickSortIndices_result;
    }
    
    private static void Math_QuickSortIndices(int left, int right) {
        final int l_hold = left;
        final int r_hold = right;
        final int pivot_i = Math_quickSortIndices_result[left];
        int pivot = Math_quickSortIndices_data[pivot_i * Math_quickSortIndices_nbItemPerValue + Math_quickSortIndices_itemNb];
        while (left < right) {
            while (Math_quickSortIndices_data[Math_quickSortIndices_result[right] * Math_quickSortIndices_nbItemPerValue + Math_quickSortIndices_itemNb] >= pivot && left < right) {
                --right;
            }
            if (left != right) {
                Math_quickSortIndices_result[left] = Math_quickSortIndices_result[right];
                ++left;
            }
            while (Math_quickSortIndices_data[Math_quickSortIndices_result[left] * Math_quickSortIndices_nbItemPerValue + Math_quickSortIndices_itemNb] <= pivot && left < right) {
                ++left;
            }
            if (left != right) {
                Math_quickSortIndices_result[right] = Math_quickSortIndices_result[left];
                --right;
            }
        }
        Math_quickSortIndices_result[left] = pivot_i;
        pivot = left;
        left = l_hold;
        right = r_hold;
        if (left < pivot) {
            Math_QuickSortIndices(left, pivot - 1);
        }
        if (right > pivot) {
            Math_QuickSortIndices(pivot + 1, right);
        }
    }
    
    private static int Math_BezierUtility(final int v1, final int v2, final int v3, final int mum1, final int mum12, final int mu2) {
        return (v1 * mum12 + 2 * v2 * mum1 + v3 * mu2) / (1 << GLLibConfig.math_fixedPointBase * 2);
    }
    
    static void Math_Bezier2D(final int x1, final int y1, final int x2, final int y2, final int x3, final int y3, final int interp) {
        final int mu2 = interp * interp;
        int mum1 = s_math_F_1 - interp;
        final int mum2 = mum1 * mum1;
        mum1 *= interp;
        s_math_bezierX = Math_BezierUtility(x1, x2, x3, mum1, mum2, mu2);
        s_math_bezierY = Math_BezierUtility(y1, y2, y3, mum1, mum2, mu2);
    }
    
    static void Math_Bezier3D(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2, final int x3, final int y3, final int z3, final int interp) {
        final int mu2 = interp * interp;
        int mum1 = s_math_F_1 - interp;
        final int mum2 = mum1 * mum1;
        mum1 *= interp;
        s_math_bezierX = Math_BezierUtility(x1, x2, x3, mum1, mum2, mu2);
        s_math_bezierY = Math_BezierUtility(y1, y2, y3, mum1, mum2, mu2);
        s_math_bezierZ = Math_BezierUtility(z1, z2, z3, mum1, mum2, mu2);
    }
    
    static int Math_FixedPoint_Add(final int summand1, final int summand2) {
        final long result = summand1 + (long)summand2;
        if (result > 2147483647L) {
            Assert(false, "Math_FixedPoint_Add(): Multiplication Integer Overflow");
        }
        return (int)result;
    }
    
    static int Math_FixedPoint_Subtract(final int minuend, final int subtrahend) {
        final long result = minuend - (long)subtrahend;
        if (result < -2147483648L) {
            Assert(false, "Math_FixedPoint_Add(): Multiplication Integer Overflow");
        }
        return (int)result;
    }
    
    static int Math_FixedPoint_Multiply(final int multiplicand, final int multiplier) {
        final long result = multiplicand * (long)multiplier + (s_math_F_1 >> 1) >> GLLibConfig.math_fixedPointBase;
        if (result > 2147483647L) {
            Assert(false, "Math_FixedPoint_Multiply(): Multiplication Integer Overflow");
        }
        return (int)result;
    }
    
    static int Math_FixedPoint_Divide(final int dividend, final int divisor) {
        if (divisor == 0) {
            Assert(false, "Math_FixedPoint_Divide(): Division by Zero");
        }
        return (int)(((long)dividend << GLLibConfig.math_fixedPointBase << 1) / divisor + 1L) >> 1;
    }
    
    static int Math_FixedPoint_Square(final int value) {
        return Math_FixedPoint_Multiply(value, value);
    }
    
    static int Math_FixedPoint_Round(final int value) {
        return value + (s_math_F_1 >> 1) >> GLLibConfig.math_fixedPointBase << GLLibConfig.math_fixedPointBase;
    }
    
    static int Math_FixedPoint_Sqrt(final int value) {
        if (value == 0 || value == s_math_F_1) {
            return value;
        }
        final int adj = ((GLLibConfig.math_fixedPointBase & 0x1) != 0x0) ? 1 : 0;
        long r = value;
        long b = 1 << 30 - adj;
        long q = 0L;
        while (b >= 256L) {
            final long t = q + b;
            if (r >= t) {
                r -= t;
                q = t + b;
            }
            r <<= 1;
            b >>= 1;
        }
        q >>= 16 - (GLLibConfig.math_fixedPointBase >> 1) - adj;
        return (int)q;
    }
    
    static int Math_FixedPoint_Sqrt(final long value) {
        if (value == 0L || value == s_math_F_1) {
            return (int)value;
        }
        if (value < 2147483647L) {
            return Math_FixedPoint_Sqrt((int)value);
        }
        int bshft = 30 - GLLibConfig.math_fixedPointBase;
        int b = 1073741824;
        int g = 0;
        long val = value;
        do {
            final long temp = (long)(g + g + b) << bshft;
            if (val >= temp) {
                g += b;
                val -= temp;
            }
            b >>= 1;
        } while (bshft-- >= 0);
        return g;
    }
    
    static int Math_FixedPoint_NormPow(final int x, final int y) {
        final long result = x * (long)x + y * (long)y + s_math_F_05 >> GLLibConfig.math_fixedPointBase;
        if (result > 2147483647L) {
            Assert(false, "Math_FixedPoint_NormPow(): Multiplication Integer Overflow");
        }
        return (int)result;
    }
    
    static int Math_FixedPoint_Norm(final int x, final int y) {
        return Math_FixedPoint_Sqrt(x * (long)x + y * (long)y + s_math_F_05 >> GLLibConfig.math_fixedPointBase);
    }
    
    static int Math_FixedPoint_Det(final int x1, final int y1, final int x2, final int y2) {
        return Math_FixedPoint_Multiply(x1, y2) - Math_FixedPoint_Multiply(x2, y1);
    }
    
    static int Math_FixedPoint_DotProduct(final int x1, final int y1, final int x2, final int y2) {
        return Math_FixedPoint_Multiply(x1, x2) + Math_FixedPoint_Multiply(y1, y2);
    }
    
    static int Math_FixedPoint_RadiansToDegrees(final int angle) {
        return Math_FixedPoint_Multiply(angle, ratioRadiansToDegrees);
    }
    
    static int Math_FixedPoint_DegreesToRadians(final int angle) {
        return Math_FixedPoint_Divide(angle, ratioRadiansToDegrees);
    }
    
    static int Math_FixedPoint_RadiansToAngleFixedPoint(final int angle) {
        return Math_FixedPoint_Multiply(Math_FixedPoint_Multiply(angle, ratioRadiansToDegrees), ratioDegreesToAngleFixedPoint);
    }
    
    static int Math_FixedPoint_DegreesToAngleFixedPoint(final int angle) {
        return Math_FixedPoint_Multiply(angle, ratioDegreesToAngleFixedPoint);
    }
    
    static int Math_FixedPoint_PointLineDistance(final int in_lineX1, final int in_lineY1, final int in_lineX2, final int in_lineY2, final int in_pointX, final int in_pointY) {
        final int dx = in_lineX1 - in_lineX2;
        final int dy = in_lineY1 - in_lineY2;
        int x;
        int y;
        if (dx == 0) {
            x = in_lineX1;
            y = in_pointY;
        }
        else if (dy == 0) {
            x = in_pointX;
            y = in_lineY1;
        }
        else {
            final int m1 = Math_FixedPoint_Divide(dy, dx);
            final int b1 = -Math_FixedPoint_Multiply(m1, in_lineX1) + in_lineY1;
            final int m2 = -Math_FixedPoint_Divide(dx, dy);
            final int b2 = -Math_FixedPoint_Multiply(m2, in_pointX) + in_pointY;
            x = Math_FixedPoint_Divide(b1 - b2, m2 - m1);
            y = Math_FixedPoint_Multiply(m1, x) + b1;
        }
        s_Math_distPointLineX = x;
        s_Math_distPointLineY = y;
        return Math_FixedPoint_Norm(x - in_pointX, y - in_pointY);
    }
    
    static int Math_FixedPoint_LineCircleIntersect(final int in_x1, final int in_y1, final int in_x2, final int in_y2, final int in_circleX, final int in_circleY, final int in_radius) {
        final int sX = in_x1 - in_circleX;
        final int sY = in_y1 - in_circleY;
        final int eX = in_x2 - in_circleX;
        final int eY = in_y2 - in_circleY;
        final long dX = eX - sX;
        final long dY = eY - sY;
        int x1;
        int x2;
        int y1;
        int y2;
        if (dY == 0L) {
            if (eY < -in_radius || eY > in_radius) {
                return 0;
            }
            x1 = Math_FixedPoint_Sqrt(Math_FixedPoint_Square(in_radius) - Math_FixedPoint_Square(eY));
            x2 = -x1;
            y1 = eY;
            y2 = eY;
        }
        else if (dX == 0L) {
            if (eY < -in_radius || eY > in_radius) {
                return 0;
            }
            x1 = eX;
            x2 = eX;
            y1 = Math_FixedPoint_Sqrt(Math_FixedPoint_Square(in_radius) - Math_FixedPoint_Square(eX));
            y2 = -y1;
        }
        else {
            final long D = sX * (long)eY - eX * (long)sY >> GLLibConfig.math_fixedPointBase;
            final long dR_SQR = dX * dX + dY * dY >> GLLibConfig.math_fixedPointBase;
            final long discriminant = Math_FixedPoint_Square(in_radius) * dR_SQR - D * D >> GLLibConfig.math_fixedPointBase;
            if (discriminant < 0L || dR_SQR == 0L) {
                return 0;
            }
            if (discriminant == 0L) {
                x1 = (x2 = (int)(D * dY / dR_SQR));
                y1 = (y2 = (int)(D * dX / dR_SQR));
            }
            else {
                final long sqrtDisc = Math_FixedPoint_Sqrt(discriminant);
                long tmp1 = D * dY;
                long tmp2 = ((dY < 0L) ? -1 : 1) * dX * sqrtDisc;
                x1 = (int)((tmp1 + tmp2) / dR_SQR);
                x2 = (int)((tmp1 - tmp2) / dR_SQR);
                tmp1 = -D * dX;
                tmp2 = Math.abs(dY) * sqrtDisc;
                y1 = (int)((tmp1 + tmp2) / dR_SQR);
                y2 = (int)((tmp1 - tmp2) / dR_SQR);
            }
        }
        s_Math_intersectPoints[0][0] = x1 + in_circleX;
        s_Math_intersectPoints[0][1] = y1 + in_circleY;
        s_Math_intersectPoints[1][0] = x2 + in_circleX;
        s_Math_intersectPoints[1][1] = y2 + in_circleY;
        return (x1 == x2 && y1 == y2) ? 2 : 4;
    }
    
    static int Math_FixedPoint_LineRectangleIntersect(final int in_x1, final int in_y1, final int in_x2, final int in_y2, final int in_rectX, final int in_rectY, final int in_rectW, final int in_rectH) {
        final int leftX = in_rectX;
        final int rightX = in_rectX + in_rectW;
        final int topY = in_rectY;
        final int bottomY = in_rectY + in_rectH;
        int x1;
        int y1;
        int x2;
        int y2;
        if (in_x1 - in_x2 == 0) {
            if (in_x2 < leftX || in_x2 > rightX) {
                return 0;
            }
            x1 = in_x2;
            y1 = topY;
            x2 = in_x2;
            y2 = bottomY;
        }
        else {
            final int m = Math_FixedPoint_Divide(in_y1 - in_y2, in_x1 - in_x2);
            if (m == 0) {
                if (in_y2 < topY || in_y2 > bottomY) {
                    return 0;
                }
                x1 = leftX;
                y1 = in_y2;
                x2 = rightX;
                y2 = in_y2;
            }
            else {
                final int b = -Math_FixedPoint_Multiply(m, in_x2) + in_y2;
                x1 = leftX;
                y1 = Math_FixedPoint_Multiply(m, x1) + b;
                if (y1 < topY || y1 > bottomY) {
                    y1 = ((y1 < topY) ? topY : bottomY);
                    x1 = Math_FixedPoint_Divide(b - y1, -m);
                    if (x1 < leftX || x1 > rightX) {
                        return 0;
                    }
                }
                x2 = rightX;
                y2 = Math_FixedPoint_Multiply(m, x2) + b;
                if (y2 < topY || y2 > bottomY) {
                    y2 = ((y2 < topY) ? topY : bottomY);
                    x2 = Math_FixedPoint_Divide(b - y2, -m);
                    if (x2 < leftX || x2 > rightX) {
                        return 0;
                    }
                }
            }
        }
        s_Math_intersectPoints[0][0] = x1;
        s_Math_intersectPoints[0][1] = y1;
        s_Math_intersectPoints[1][0] = x2;
        s_Math_intersectPoints[1][1] = y2;
        return (x1 == x2 && y1 == y2) ? 2 : 4;
    }
    
    static String ConvertFixedPointToString(int value, final int precision) {
        if (precision == 0) {
            return "" + (value >> GLLibConfig.math_fixedPointBase);
        }
        String str = "";
        for (int i = -1; i < precision; ++i) {
            final int tmp = value >> GLLibConfig.math_fixedPointBase;
            str = ((i == -1) ? (tmp + ".") : (str + tmp));
            value -= tmp * s_math_F_1;
            value *= 10;
        }
        return str;
    }
    
    static final int Math_Abs(final int a) {
        return Math.abs(a);
    }
    
    static final long Math_Abs(final long a) {
        return Math.abs(a);
    }
    
    static final int Math_Max(final int a, final int b) {
        return Math.max(a, b);
    }
    
    static final long Math_Max(final long a, final long b) {
        return Math.max(a, b);
    }
    
    static final int Math_Min(final int a, final int b) {
        return Math.min(a, b);
    }
    
    static final long Math_Min(final long a, final long b) {
        return Math.min(a, b);
    }
    
    public InputStream GetResourceAsStream(final String s) {
        final InputStream is = "".getClass().getResourceAsStream(s);
        return is;
    }
    
    static void Pack_Open(final String filename) {
        if (filename == null) {
            Assert(false, "Pack_Open.filename is null");
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("Pack_Open(" + filename + ")");
        }
        if (s_pack_filename != null && filename.compareTo(s_pack_filename) == 0) {
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("Pack_Open(" + filename + ").file already open");
            }
            return;
        }
        Pack_Close();
        s_pack_filename = filename;
        s_pack_is = Pack_GetInputStreamFromName(s_pack_filename);
        if (s_pack_is == null) {
            Assert(false, "Pack_Open.unable to find file");
        }
        s_pack_nbData = (short)Pack_Read16();
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("   nb of data in pack : " + s_pack_nbData);
        }
        s_pack_subPack_nbOf = (short)Pack_Read16();
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("   nb of subpack for this pack : " + s_pack_subPack_nbOf);
        }
        s_pack_subPack_fat = new short[s_pack_subPack_nbOf];
        for (int i = 0; i < s_pack_subPack_nbOf; ++i) {
            s_pack_subPack_fat[i] = (short)Pack_Read16();
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("   subpack " + i + " start with data : " + s_pack_subPack_fat[i]);
            }
        }
        s_pack_subPack_curSubPack = 0;
        Pack_GetDataOffset();
    }
    
    private static InputStream Pack_GetInputStreamFromName(final String strName) {
        InputStream pStream;
        if (GLLibConfig.rms_usePackRead && !strName.startsWith("/")) {
            pStream = GetRmsInputStream(strName);
        }
        else if (GLLibConfig.pack_keepLoaded) {
            if (s_pack_HashIndex == null) {
                s_pack_HashIndex = new Hashtable();
                s_pack_HashSize = new Hashtable();
                try {
                    s_pack_is = s_gllib_instance.GetResourceAsStream("/999");
                    final int nCount = Pack_Read32();
                    s_pack_BinaryCache = new byte[nCount][];
                    for (int i = 0; i < nCount; ++i) {
                        final int nStrLength = Pack_Read32();
                        final byte[] pStr = new byte[nStrLength];
                        s_pack_is.read(pStr);
                        final String strFileName = new String(pStr);
                        final int nSize = Pack_Read32();
                        s_pack_HashIndex.put("/" + strFileName, new Integer(i));
                        s_pack_HashSize.put("/" + strFileName, new Integer(nSize));
                    }
                    Pack_Close();
                }
                catch (final Exception e) {
                    Dbg("   Exception while reading file INDEX");
                }
            }
            final int nDataIndex = ((Integer)s_pack_HashIndex.get(strName)).intValue();
            if (s_pack_BinaryCache[nDataIndex] == null) {
                final int nSize2 = ((Integer)s_pack_HashSize.get(strName)).intValue();
                s_pack_BinaryCache[nDataIndex] = new byte[nSize2];
                try {
                    (s_pack_is = s_gllib_instance.GetResourceAsStream(strName)).read(s_pack_BinaryCache[nDataIndex]);
                    s_pack_is.close();
                    s_pack_is = null;
                }
                catch (final Exception e2) {
                    Dbg("   Exception while reading file to cache : " + strName);
                }
            }
            if (s_pack_BinaryCache[nDataIndex] == null) {
                Assert(false, "   s_pack_BinaryCache[nDataIndex]==null error");
            }
            pStream = new ByteArrayInputStream(s_pack_BinaryCache[nDataIndex]);
        }
        else {
            pStream = s_gllib_instance.GetResourceAsStream(strName);
        }
        return pStream;
    }
    
    static void Pack_ReleaseBinaryCache(final String filename) {
        if (GLLibConfig.pack_keepLoaded) {
            int nDataIndex = ((Integer)s_pack_HashIndex.get(filename)).intValue();
            if (s_pack_BinaryCache[nDataIndex] != null) {
                final short nbSubPack = Mem_GetShort(s_pack_BinaryCache[nDataIndex], 2);
                s_pack_BinaryCache[nDataIndex] = null;
                for (int i = 1; i < nbSubPack; ++i) {
                    final String strSubPack = filename + "." + i;
                    nDataIndex = ((Integer)s_pack_HashIndex.get(strSubPack)).intValue();
                    s_pack_BinaryCache[nDataIndex] = null;
                }
            }
        }
    }
    
    private static void Pack_GetDataOffset() {
        int nbData;
        if (s_pack_subPack_curSubPack == s_pack_subPack_nbOf - 1) {
            nbData = s_pack_nbData - s_pack_subPack_fat[s_pack_subPack_curSubPack];
        }
        else {
            nbData = s_pack_subPack_fat[s_pack_subPack_curSubPack + 1] - s_pack_subPack_fat[s_pack_subPack_curSubPack];
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("   nb of data in this subpack : " + nbData);
        }
        s_pack_offset = new int[nbData + 1];
        for (int i = 0; i < nbData + 1; ++i) {
            s_pack_offset[i] = Pack_Read32();
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("   data " + i + " is @ offset : " + s_pack_offset[i]);
            }
        }
    }
    
    static void Pack_Close() {
        if (s_pack_is != null) {
            try {
                s_pack_is.close();
            }
            catch (final Exception ex) {}
            s_pack_is = null;
        }
        s_pack_curOffset = 0;
        if (GLLibConfig.rms_usePackRead) {
            s_rms_buffer = null;
        }
        Gc();
    }
    
    static int Pack_PositionAtData(int idx) {
        if (idx < 0) {
            Assert(false, "Pack_PositionAtData.idx is invalid");
        }
        if (idx >= s_pack_nbData) {
            Assert(false, "Pack_PositionAtData.idx is invalid");
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("Pack_PositionAtData(" + idx + ")  current sub : " + s_pack_subPack_curSubPack);
        }
        int subpack;
        for (subpack = s_pack_subPack_nbOf - 1; subpack >= 0 && s_pack_subPack_fat[subpack] > idx; --subpack) {}
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("   data " + idx + " is in subpack : " + subpack);
        }
        if (s_pack_subPack_curSubPack != subpack) {
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("   opening subpack : " + subpack);
            }
            s_pack_subPack_curSubPack = subpack;
            Pack_Close();
            if (s_pack_subPack_curSubPack == 0) {
                final String name = s_pack_filename;
                s_pack_filename = null;
                Pack_Open(name);
            }
            else {
                s_pack_is = Pack_GetInputStreamFromName(s_pack_filename + "." + s_pack_subPack_curSubPack);
                Pack_GetDataOffset();
            }
        }
        else if (s_pack_is == null) {
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("   reopening subpack : " + subpack);
            }
            if (s_pack_subPack_curSubPack == 0) {
                final String name = s_pack_filename;
                s_pack_filename = null;
                Pack_Open(name);
            }
            else {
                s_pack_is = Pack_GetInputStreamFromName(s_pack_filename + "." + s_pack_subPack_curSubPack);
            }
        }
        idx -= s_pack_subPack_fat[s_pack_subPack_curSubPack];
        final int offset = s_pack_offset[idx];
        int size = s_pack_offset[idx + 1] - s_pack_offset[idx];
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("   data is at index " + idx + " in this subpack @ offset " + offset + " (" + size + " byte)");
        }
        Pack_Seek(offset);
        s_pack_lastDataIsCompress = false;
        if (size > 0) {
            s_pack_lastDataReadMimeType = (Pack_Read() & 0xFF);
            if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataReadMimeType >= 127) {
                s_pack_lastDataReadMimeType -= 127;
                s_pack_lastDataIsCompress = true;
            }
            --size;
        }
        if (GLLibConfig.pack_dbgDataAccess && MIME_type != null) {
            Dbg("   data mime type is " + s_pack_lastDataReadMimeType + " (" + GetMIME(s_pack_lastDataReadMimeType) + ")");
        }
        return size;
    }
    
    static byte[] Pack_ReadData(final int idx) {
        if (idx < 0) {
            Assert(false, "Pack_ReadData.idx is invalid");
        }
        if (idx >= s_pack_nbData) {
            Assert(false, "Pack_ReadData.idx is invalid");
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("Pack_ReadData(" + idx + ")");
        }
        final int size = Pack_PositionAtData(idx);
        byte[] data = null;
        if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataIsCompress) {
            try {
                LZMA_Inflate(s_pack_is, size);
                s_pack_curOffset += size;
                data = m_outStream;
                m_outStream = null;
            }
            catch (final Exception e) {
                Assert(false, "LZMA decompression failed : " + e.toString());
            }
        }
        else {
            data = new byte[size];
            Pack_ReadFully(data, 0, data.length);
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("     Pack_ReadData(" + idx + ")  DONE");
        }
        return data;
    }
    
    static void Pack_Seek(int addr) {
        if (s_pack_curOffset == addr) {
            return;
        }
        if (s_pack_curOffset > addr) {
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("Pack Close BAD READING ORDER");
            }
            Pack_Close();
            if (s_pack_subPack_curSubPack == 0) {
                s_pack_is = Pack_GetInputStreamFromName(s_pack_filename);
            }
            else {
                s_pack_is = Pack_GetInputStreamFromName(s_pack_filename + "." + s_pack_subPack_curSubPack);
            }
            if (s_pack_is == null) {
                Assert(false, "Pack_Seek.internal error");
            }
        }
        else {
            addr -= s_pack_curOffset;
        }
        Pack_Skip(addr);
    }
    
    static void Pack_Skip(int nb) {
        if (nb == 0) {
            return;
        }
        if (GLLibConfig.pack_skipbufferSize == 0) {
            s_pack_curOffset += nb;
            try {
                while (nb > 0) {
                    nb -= (int)s_pack_is.skip(nb);
                }
            }
            catch (final Exception e) {
                Assert(false, "Pack_Skip.IO exception occured");
            }
        }
        else {
            if (s_Pack_SkipBuffer == null) {
                s_Pack_SkipBuffer = new byte[GLLibConfig.pack_skipbufferSize];
            }
            while (nb > GLLibConfig.pack_skipbufferSize) {
                Pack_ReadFully(s_Pack_SkipBuffer, 0, GLLibConfig.pack_skipbufferSize);
                nb -= GLLibConfig.pack_skipbufferSize;
            }
            if (nb > 0) {
                Pack_ReadFully(s_Pack_SkipBuffer, 0, nb);
            }
        }
    }
    
    static int Pack_Read() {
        int read = 0;
        try {
            read = s_pack_is.read();
        }
        catch (final Exception e) {
            Assert(false, "Pack_Read.IO exception occured");
        }
        if (read < 0) {
            Assert(false, "Pack_Read.EOF");
        }
        ++s_pack_curOffset;
        return read;
    }
    
    static int Pack_Read16() {
        return (Pack_Read() & 0xFF) | (Pack_Read() & 0xFF) << 8;
    }
    
    static int Pack_Read32() {
        return (Pack_Read() & 0xFF) | (Pack_Read() & 0xFF) << 8 | ((Pack_Read() & 0xFF) << 16 | (Pack_Read() & 0xFF) << 24);
    }
    
    static int Pack_ReadFully(final byte[] array, final int offset, final int length) {
        if (array == null) {
            Assert(false, "Pack_ReadFully.array is null");
        }
        if (offset < 0) {
            Assert(false, "Pack_ReadFully.offset is negative");
        }
        if (length < 0) {
            Assert(false, "Pack_ReadFully.length is negative");
        }
        if (offset + length > array.length) {
            Assert(false, "Pack_ReadFully.offset+length is bigger than array size");
        }
        int off = offset;
        int len = length;
        int read = 0;
        try {
            while (len > 0) {
                read = s_pack_is.read(array, off, len);
                if (read < 0) {
                    Assert(false, "Pack_ReadFully.EOF");
                }
                len -= read;
                off += read;
            }
        }
        catch (final Exception e) {
            Assert(false, "Pack_Read.IO exception occured");
        }
        s_pack_curOffset += length;
        return length;
    }
    
    static Object Pack_ReadArray(final int idx) {
        if (idx < 0) {
            Assert(false, "Pack_ReadArray.idx is invalid");
        }
        if (idx >= s_pack_nbData) {
            Assert(false, "Pack_ReadArray.idx is invalid");
        }
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("Pack_ReadArray(" + idx + ")");
        }
        final int size = Pack_PositionAtData(idx);
        if (GLLibConfig.pack_dbgDataAccess) {
            Dbg("size of data is " + size);
        }
        Stream_readOffset = 0;
        Object array;
        if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataIsCompress) {
            byte[] data = Pack_ReadData(idx);
            ByteArrayInputStream bis = new ByteArrayInputStream(data);
            array = Mem_ReadArray(bis);
            bis = null;
            data = null;
        }
        else {
            array = Mem_ReadArray(s_pack_is);
            s_pack_curOffset += Stream_readOffset;
        }
        return array;
    }
    
    static void Pack_LoadMIME(final String filename) {
        if (filename == null) {
            Assert(false, "Pack_LoadMIME.filename is null");
        }
        if (MIME_type == null) {
            final InputStream is = s_pack_is;
            s_pack_is = Pack_GetInputStreamFromName(filename);
            final int nbOfMime = Pack_Read();
            if (GLLibConfig.pack_dbgDataAccess) {
                Dbg("nb Of MIME type : " + nbOfMime);
            }
            MIME_type = new byte[nbOfMime][];
            for (int i = 0; i < nbOfMime; ++i) {
                final int len = Pack_Read();
                Pack_ReadFully(MIME_type[i] = new byte[len], 0, len);
            }
            try {
                s_pack_is.close();
            }
            catch (final Exception e) {
                Assert(false, "Pack_LoadMIME.IO Error");
            }
            s_pack_is = is;
        }
    }
    
    static String GetMIME(final int idx) {
        if (MIME_type == null) {
            Assert(false, "GetMIME. MIME type not loaded yet, use Pack_LoadMIME first");
        }
        if (idx >= MIME_type.length) {
            return "";
        }
        try {
            return new String(MIME_type[idx], "UTF-8");
        }
        catch (final Exception e) {
            return "";
        }
    }
    
    static int GetNBData() {
        return s_pack_nbData;
    }
    
    private static int LZMA_RangeDecoderReadByte() {
        if (inputIndex == m_inSize) {
            m_ExtraBytes = 1;
            return 255;
        }
        return m_Buffer[inputIndex++] & 0xFF;
    }
    
    private static void LZMA_RangeDecoderInit(final byte[] stream, final int bufferSize) {
        m_Buffer = stream;
        m_inSize = bufferSize;
        inputIndex = 0;
        m_ExtraBytes = 0;
        m_Code = 0L;
        m_Range = 4294967295L;
        for (int i = 0; i < 5; ++i) {
            m_Code = (m_Code << 8 | (long)LZMA_RangeDecoderReadByte());
        }
    }
    
    private static int LZMA_RangeDecoderBitDecode(final int prob) {
        final long bound = (m_Range >> 11) * m_lzmaInternalData[prob];
        if (m_Code < bound) {
            m_Range = bound;
            final short[] lzmaInternalData = m_lzmaInternalData;
            lzmaInternalData[prob] += (short)(2048 - m_lzmaInternalData[prob] >> 5);
            if (m_Range < 16777216L) {
                m_Code = (m_Code << 8 | (long)LZMA_RangeDecoderReadByte());
                m_Range <<= 8;
            }
            return 0;
        }
        m_Range -= bound;
        m_Code -= bound;
        final short[] lzmaInternalData2 = m_lzmaInternalData;
        lzmaInternalData2[prob] -= (short)(m_lzmaInternalData[prob] >> 5);
        if (m_Range < 16777216L) {
            m_Code = (m_Code << 8 | (long)LZMA_RangeDecoderReadByte());
            m_Range <<= 8;
        }
        return 1;
    }
    
    private static int LZMA_LiteralDecodeMatch(final int prob, byte matchByte) {
        int symbol = 1;
        do {
            final int matchBit = matchByte >> 7 & 0x1;
            matchByte <<= 1;
            final int bit = LZMA_RangeDecoderBitDecode(prob + (1 + matchBit << 8) + symbol);
            symbol = (symbol << 1 | bit);
            if (matchBit != bit) {
                while (symbol < 256) {
                    symbol = (symbol << 1 | LZMA_RangeDecoderBitDecode(prob + symbol));
                }
                break;
            }
        } while (symbol < 256);
        return symbol;
    }
    
    private static int LZMA_LiteralDecode(final int probs) {
        int symbol = 1;
        do {
            symbol = (symbol << 1 | LZMA_RangeDecoderBitDecode(probs + symbol));
        } while (symbol < 256);
        return symbol;
    }
    
    private static int LZMA_RangeDecoderBitTreeDecode(final int probs, final int numLevels) {
        int mi = 1;
        for (int i = numLevels; i > 0; --i) {
            mi = (mi << 1) + LZMA_RangeDecoderBitDecode(probs + mi);
        }
        return mi - (1 << numLevels);
    }
    
    private static int LZMA_LenDecode(final int p, final int posState) {
        if (LZMA_RangeDecoderBitDecode(p + 0) == 0) {
            return LZMA_RangeDecoderBitTreeDecode(p + 2 + (posState << 3), 3);
        }
        if (LZMA_RangeDecoderBitDecode(p + 1) == 0) {
            return 8 + LZMA_RangeDecoderBitTreeDecode(p + 130 + (posState << 3), 3);
        }
        return 16 + LZMA_RangeDecoderBitTreeDecode(p + 258, 8);
    }
    
    private static int LZMA_RangeDecoderReverseBitTreeDecode(final int probs, final int numLevels) {
        int mi = 1;
        int symbol = 0;
        for (int i = 0; i < numLevels; ++i) {
            final int bit = LZMA_RangeDecoderBitDecode(probs + mi);
            mi = (mi << 1) + bit;
            symbol |= bit << i;
        }
        return symbol;
    }
    
    private static int LZMA_RangeDecoderDecodeDirectBits(final int numTotalBits) {
        long range = m_Range;
        long code = m_Code;
        int result = 0;
        for (int i = numTotalBits; i > 0; --i) {
            range >>= 1;
            result <<= 1;
            if (code >= range) {
                code -= range;
                result |= 0x1;
            }
            if (range < 16777216L) {
                range <<= 8;
                code = (code << 8 | (long)LZMA_RangeDecoderReadByte());
            }
        }
        m_Range = range;
        m_Code = code;
        return result;
    }
    
    private static void LZMA_Decode(final int bufferSize, final int lc, final int lp, final int pb, final byte[] inStream, final int outSize) {
        final int inSize = inStream.length;
        final int numProbs = 1846 + (768 << lc + lp);
        final short[] buffer = m_lzmaInternalData;
        int state = 0;
        boolean previousIsMatch = false;
        int previousByte = 0;
        int rep0 = 1;
        int rep2 = 1;
        int rep3 = 1;
        int rep4 = 1;
        int nowPos = 0;
        final int posStateMask = (1 << pb) - 1;
        final int literalPosMask = (1 << lp) - 1;
        int len = 0;
        if (bufferSize < numProbs << 1) {
            return;
        }
        for (int i = 0; i < numProbs; ++i) {
            buffer[i] = 1024;
        }
        LZMA_RangeDecoderInit(inStream, inSize);
        while (nowPos < outSize) {
            final int posState = nowPos & posStateMask;
            if (LZMA_RangeDecoderBitDecode(0 + (state << 4) + posState) == 0) {
                final int probs = 1846 + 768 * (((nowPos & literalPosMask) << lc) + ((previousByte & 0xFF) >> 8 - lc));
                if (state < 4) {
                    state = 0;
                }
                else if (state < 10) {
                    state -= 3;
                }
                else {
                    state -= 6;
                }
                if (previousIsMatch) {
                    final byte matchByte = m_outStream[nowPos - rep0];
                    previousByte = (LZMA_LiteralDecodeMatch(probs, matchByte) & 0xFF);
                    previousIsMatch = false;
                }
                else {
                    previousByte = (LZMA_LiteralDecode(probs) & 0xFF);
                }
                m_outStream[nowPos++] = (byte)previousByte;
            }
            else {
                previousIsMatch = true;
                if (LZMA_RangeDecoderBitDecode(192 + state) == 1) {
                    if (LZMA_RangeDecoderBitDecode(204 + state) == 0) {
                        if (LZMA_RangeDecoderBitDecode(240 + (state << 4) + posState) == 0) {
                            state = ((state < 7) ? 9 : 11);
                            previousByte = (m_outStream[nowPos - rep0] & 0xFF);
                            m_outStream[nowPos++] = (byte)previousByte;
                            continue;
                        }
                    }
                    else {
                        int distance;
                        if (LZMA_RangeDecoderBitDecode(216 + state) == 0) {
                            distance = rep2;
                        }
                        else {
                            if (LZMA_RangeDecoderBitDecode(228 + state) == 0) {
                                distance = rep3;
                            }
                            else {
                                distance = rep4;
                                rep4 = rep3;
                            }
                            rep3 = rep2;
                        }
                        rep2 = rep0;
                        rep0 = distance;
                    }
                    len = LZMA_LenDecode(1332, posState);
                    state = ((state < 7) ? 8 : 11);
                }
                else {
                    rep4 = rep3;
                    rep3 = rep2;
                    rep2 = rep0;
                    state = ((state < 7) ? 7 : 10);
                    len = LZMA_LenDecode(818, posState);
                    final int posSlot = LZMA_RangeDecoderBitTreeDecode(432 + (((len < 4) ? len : 3) << 6), 6);
                    if (posSlot >= 4) {
                        final int numDirectBits = (posSlot >> 1) - 1;
                        rep0 = (0x2 | (posSlot & 0x1)) << numDirectBits;
                        if (posSlot < 14) {
                            rep0 += LZMA_RangeDecoderReverseBitTreeDecode(688 + rep0 - posSlot - 1, numDirectBits);
                        }
                        else {
                            rep0 += LZMA_RangeDecoderDecodeDirectBits(numDirectBits - 4) << 4;
                            rep0 += LZMA_RangeDecoderReverseBitTreeDecode(802, 4);
                        }
                    }
                    else {
                        rep0 = posSlot;
                    }
                    ++rep0;
                }
                len += 2;
                do {
                    previousByte = (m_outStream[nowPos - rep0] & 0xFF);
                    m_outStream[nowPos++] = (byte)previousByte;
                } while (--len > 0 && nowPos < outSize);
            }
        }
    }
    
    private static void LZMA_Inflate(final InputStream is, final int size) throws Exception {
        if (GLLibConfig.pack_supportLZMADecompression) {
            byte[] header = new byte[13];
            byte[] data = new byte[size - 13];
            Stream_ReadFully(is, header, 0, 13);
            Stream_ReadFully(is, data, 0, size - 13);
            int[] properties = new int[5];
            for (int i = 0; i < 5; ++i) {
                properties[i] = (header[i] & 0xFF);
            }
            int outSize = 0;
            for (int j = 0; j < 4; ++j) {
                outSize += (header[j + 5] & 0xFF) << (j << 3);
            }
            int prop0 = properties[0];
            final int pb = prop0 / 45;
            prop0 %= 45;
            final int lp = prop0 / 9;
            final int lc = prop0 % 9;
            final int lzmaInternalSize = 1846 + (768 << lc + lp);
            m_outStream = new byte[outSize];
            m_lzmaInternalData = new short[lzmaInternalSize];
            LZMA_Decode(lzmaInternalSize * 2, lc, lp, pb, data, outSize);
            m_lzmaInternalData = null;
            m_Buffer = null;
            properties = null;
            header = null;
            data = null;
            Gc();
        }
    }
    
    public static void LZMA_Inflate(final byte[] compressDat) throws Exception {
        if (GLLibConfig.pack_supportLZMADecompression) {
            byte[] header = new byte[13];
            byte[] data = new byte[compressDat.length - 13];
            System.arraycopy(compressDat, 0, header, 0, 13);
            System.arraycopy(compressDat, 13, data, 0, data.length);
            int[] properties = new int[5];
            for (int i = 0; i < 5; ++i) {
                properties[i] = (header[i] & 0xFF);
            }
            int outSize = 0;
            for (int j = 0; j < 4; ++j) {
                outSize += (header[j + 5] & 0xFF) << (j << 3);
            }
            int prop0 = properties[0];
            final int pb = prop0 / 45;
            prop0 %= 45;
            final int lp = prop0 / 9;
            final int lc = prop0 % 9;
            final int lzmaInternalSize = 1846 + (768 << lc + lp);
            m_outStream = new byte[outSize];
            m_lzmaInternalData = new short[lzmaInternalSize];
            LZMA_Decode(lzmaInternalSize * 2, lc, lp, pb, data, outSize);
            m_lzmaInternalData = null;
            m_Buffer = null;
            properties = null;
            header = null;
            data = null;
            Gc();
        }
    }
    
    static final void SetCurrentGraphics(final Graphics graphics) {
        if (graphics == null) {
            g = s_lastPaintGraphics;
        }
        else {
            g = graphics;
        }
    }
    
    static final void SetCurrentGraphics(final Image img) {
        if (img == null) {
            g = s_lastPaintGraphics;
        }
        else {
            g = img.getGraphics();
        }
    }
    
    static final long GetRealTime() {
        return System.currentTimeMillis();
    }
    
    static final long GetFrameTime() {
        return s_game_timeWhenFrameStart;
    }
    
    static final int GetScreenWidth() {
        return s_screenWidth;
    }
    
    static final int GetScreenHeight() {
        return s_screenHeight;
    }
    
    static final void Gc() {
        if (GLLibConfig.useSystemGc) {
            System.gc();
        }
    }
    
    static final void Translate(final int x, final int y) {
        g.translate(x, y);
    }
    
    static final int GetTranslateX() {
        return g.getTranslateX();
    }
    
    static final int GetTranslateY() {
        return g.getTranslateY();
    }
    
    static final int GetColor() {
        return g.getColor();
    }
    
    static final int GetRedComponent() {
        return g.getRedComponent();
    }
    
    static final int GetGreenComponent() {
        return g.getGreenComponent();
    }
    
    static final int GetBlueComponent() {
        return g.getBlueComponent();
    }
    
    static final int GetGrayScale() {
        return g.getGrayScale();
    }
    
    static final void SetColor(final int RGB) {
        g.setColor(RGB);
    }
    
    static final void setColor(final int red, final int green, final int blue) {
        if (red > 255) {
            Assert(false, "setColor. red is bigger than 0xFF");
        }
        if (green > 255) {
            Assert(false, "setColor. green is bigger than 0xFF");
        }
        if (blue > 255) {
            Assert(false, "setColor. blue is bigger than 0xFF");
        }
        g.setColor(red << 16 | green << 8 | blue);
    }
    
    static final void SetGrayScale(final int value) {
        if (value > 255) {
            Assert(false, "SetGrayScale. value is bigger than 0xFF");
        }
        try {
            g.setGrayScale(value);
        }
        catch (final Exception ex) {}
    }
    
    static final Font GetFont() {
        return g.getFont();
    }
    
    static final void SetStrokeStyle(final int style) {
        g.setStrokeStyle(style);
    }
    
    static final int GetStrokeStyle() {
        return g.getStrokeStyle();
    }
    
    static final void SetFont(final Font font) {
        g.setFont(font);
    }
    
    static final int GetClipX() {
        return g.getClipX();
    }
    
    static final int GetClipY() {
        return g.getClipY();
    }
    
    static final int GetClipWidth() {
        return g.getClipWidth();
    }
    
    static final int GetClipHeight() {
        return g.getClipHeight();
    }
    
    static final void ClipRect(final int x, final int y, final int width, final int height) {
        g.clipRect(x, y, width, height);
    }
    
    static final void SetClip(final int x, final int y, final int width, final int height) {
        g.setClip(x, y, width, height);
    }
    
    static final void DrawLine(int x1, int y1, int x2, int y2) {
        if (GLLibConfig.useDrawLineClippingBug && y1 > y2) {
            int tmp = x1;
            x1 = x2;
            x2 = tmp;
            tmp = y1;
            y1 = y2;
            y2 = tmp;
        }
        g.drawLine(x1, y1, x2, y2);
    }
    
    static final void FillRect(final int x, final int y, final int width, final int height) {
        if (GLLibConfig.useSafeFillRect) {
            final Image fillRectImage = Image.createImage(width, height);
            final Graphics fillRectGraphics = fillRectImage.getGraphics();
            fillRectGraphics.setColor(g.getColor());
            fillRectGraphics.fillRect(0, 0, width, height);
            g.drawImage(fillRectImage, x, y, 0);
        }
        else {
            g.fillRect(x, y, width, height);
        }
    }
    
    static final void DrawRect(final int x, final int y, final int width, final int height) {
        g.drawRect(x, y, width, height);
    }
    
    static final void DrawRoundRect(final int x, final int y, final int width, final int height, final int arcWidth, final int arcHeight) {
        g.drawRoundRect(x, y, width, height, arcWidth, arcHeight);
    }
    
    static final void FillRoundRect(final int x, final int y, final int width, final int height, final int arcWidth, final int arcHeight) {
        g.fillRoundRect(x, y, width, height, arcWidth, arcHeight);
    }
    
    static final void FillArc(final int x, final int y, final int width, final int height, final int startAngle, final int arcAngle) {
        g.fillArc(x, y, width, height, startAngle, arcAngle);
    }
    
    static final void DrawArc(final int x, final int y, final int width, final int height, final int startAngle, final int arcAngle) {
        g.drawArc(x, y, width, height, startAngle, arcAngle);
    }
    
    private static final int transformAnchorForText(int anchor) {
        if ((anchor & 0x2) != 0x0) {
            final int n;
            anchor = (n = (anchor & 0xFFFFFFFD));
            anchor = (n | 0x40);
        }
        return anchor;
    }
    
    static final void DrawString(final String str, final int x, final int y, int anchor) {
        if (str == null) {
            Assert(false, "DrawString.str is null");
        }
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawString.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawString.anchor miss horizontal positionning");
        }
        anchor = transformAnchorForText(anchor);
        try {
            g.drawString(str, x, y, anchor);
        }
        catch (final Exception ex) {}
    }
    
    static final void DrawSubstring(final String str, final int offset, final int len, final int x, final int y, int anchor) {
        if (str == null) {
            Assert(false, "DrawSubstring.str is null");
        }
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawSubstring.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawSubstring.anchor miss horizontal positionning");
        }
        if (offset >= str.length()) {
            Assert(false, "DrawSubstring.offset is invalid");
        }
        if (offset < 0) {
            Assert(false, "DrawSubstring.offset is negative");
        }
        if (offset + len > str.length()) {
            Assert(false, "DrawSubstring.len is invalid");
        }
        if (len < 0) {
            Assert(false, "DrawSubstring.len is negative");
        }
        anchor = transformAnchorForText(anchor);
        try {
            g.drawSubstring(str, offset, len, x, y, anchor);
        }
        catch (final Exception ex) {}
    }
    
    static final void DrawChar(final char character, final int x, final int y, int anchor) {
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawChar.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawChar.anchor miss horizontal positionning");
        }
        anchor = transformAnchorForText(anchor);
        try {
            g.drawChar(character, x, y, anchor);
        }
        catch (final Exception ex) {}
    }
    
    static final void DrawChars(final char[] data, final int offset, final int length, final int x, final int y, int anchor) {
        if (data == null) {
            Assert(false, "DrawChars.data is null");
        }
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawChars.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawChars.anchor miss horizontal positionning");
        }
        if (offset >= data.length) {
            Assert(false, "DrawChars.offset is invalid");
        }
        if (offset < 0) {
            Assert(false, "DrawChars.offset is negative");
        }
        if (offset + length > data.length) {
            Assert(false, "DrawChars.len is invalid");
        }
        if (length < 0) {
            Assert(false, "DrawChars.len is negative");
        }
        anchor = transformAnchorForText(anchor);
        try {
            g.drawChars(data, offset, length, x, y, anchor);
        }
        catch (final Exception ex) {}
    }
    
    static final void DrawImage(final Image img, final int x, final int y, final int anchor) {
        if (img == null) {
            Assert(false, "DrawImage.data is null");
        }
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawImage.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawImage.anchor miss horizontal positionning");
        }
        try {
            g.drawImage(img, x, y, anchor);
        }
        catch (final Exception ex) {}
    }
    
    static final void DrawRegion(final Image src, int x_src, int y_src, int width, int height, final int transform, final int x_dest, final int y_dest, final int anchor) {
        if (src == null) {
            Assert(false, "DrawRegion.src is null");
        }
        if ((anchor & 0x32) == 0x0) {
            Assert(false, "DrawRegion.anchor miss vertical positionning");
        }
        if ((anchor & 0xD) == 0x0) {
            Assert(false, "DrawRegion.anchor miss horizontal positionning");
        }
        if (transform < 0) {
            Assert(false, "DrawRegion.transform is invalid");
        }
        if (transform > 7) {
            Assert(false, "DrawRegion.transform is invalid");
        }
        if (x_src < 0) {
            Assert(false, "DrawRegion.x_src is negative");
        }
        if (y_src < 0) {
            Assert(false, "DrawRegion.y_src is negative");
        }
        if (x_src + width > src.getWidth()) {
            Assert(false, "DrawRegion.x_src+width is bigger than source image");
        }
        if (y_src + height > src.getHeight()) {
            Assert(false, "DrawRegion.x_src+height is bigger than source image");
        }
        if (GLLibConfig.useSafeDrawRegion) {
            if (x_src < 0) {
                width += x_src;
                x_src = 0;
            }
            if (x_src + width >= src.getWidth()) {
                width += src.getWidth() - (x_src + width);
            }
            if (y_src < 0) {
                height += y_src;
                y_src = 0;
            }
            if (y_src + height >= src.getHeight()) {
                height += src.getHeight() - (y_src + height);
            }
            if (height <= 0 || width <= 0) {
                return;
            }
        }
        try {
            if (GLLibConfig.sprite_drawRegionFlippedBug) {
                final Image image = Image.createImage(src, x_src, y_src, width, height, transform);
                g.drawImage(image, x_dest, y_dest, anchor);
            }
            else {
                g.drawRegion(src, x_src, y_src, width, height, transform, x_dest, y_dest, anchor);
            }
        }
        catch (final IllegalArgumentException iae) {
            Assert(false, "DrawRegion.src cannot be the current graphic context");
        }
        catch (final Exception ex) {}
    }
    
    static final void CopyArea(final int x_src, final int y_src, final int width, final int height, final int x_dest, final int y_dest, final int anchor) {
        try {
            g.copyArea(x_src, y_src, width, height, x_dest, y_dest, anchor);
        }
        catch (final IllegalArgumentException iae) {
            Assert(false, "CopyArea.region to be copied exceeds the bounds of the source image");
        }
        catch (final IllegalStateException ise) {
            Assert(false, "CopyArea.gaphic contrext cannot be the display device");
        }
        catch (final Exception ex) {}
    }
    
    static final void FillTriangle(final int x1, final int y1, final int x2, final int y2, final int x3, final int y3) {
        g.fillTriangle(x1, y1, x2, y2, x3, y3);
    }
    
    static final void DrawRGB(final int[] rgbData, final int offset, final int scanlength, final int x, final int y, final int width, final int height, final boolean processAlpha) {
        if (rgbData == null) {
            Assert(false, "DrawRGB.rgbData is null");
        }
        if (offset < 0) {
            Assert(false, "DrawRGB. invalid parameter: offset < 0");
        }
        if (width < 0) {
            Assert(false, "DrawRGB. invalid parameter: width < 0");
        }
        if (height < 0) {
            Assert(false, "DrawRGB. invalid parameter: height < 0");
        }
        if (scanlength < 0) {
            Assert(false, "DrawRGB. invalid parameter: scanlength < 0");
        }
        if (offset + width + (height - 1) * scanlength > rgbData.length) {
            Assert(false, "DrawRGB. invalid parameter(s) out of array bounds");
        }
        try {
            if (GLLibConfig.useDrawPartialRGB) {
                drawPartialRGB(g, rgbData, scanlength, offset % scanlength, offset / scanlength, x, y, width, height, processAlpha);
            }
            else {
                g.drawRGB(rgbData, offset, scanlength, x, y, width, height, processAlpha);
            }
        }
        catch (final Exception ex) {}
    }
    
    public static final void drawPartialRGB(final Graphics g, final int[] rgbData, final int scanlength, final int srcX, final int srcY, final int x, final int y, final int width, final int height, final boolean processAlpha) {
        drawPartialRGB(g, GetScreenWidth(), GetScreenHeight(), rgbData, scanlength, srcX, srcY, x, y, width, height, processAlpha);
    }
    
    public static final void drawPartialRGB(final Graphics g, final int screenWidth, final int screenHeight, final int[] rgbData, final int scanlength, final int srcX, final int srcY, int x, int y, int width, int height, final boolean processAlpha) {
        int offset = srcX + srcY * scanlength;
        if (g == s_lastPaintGraphics) {
            if (x >= screenWidth || x + width <= 0 || y >= screenHeight || y + height <= 0) {
                return;
            }
            if (x <= 0) {
                offset -= x;
                width += x;
                x = 0;
            }
            if (x + width >= screenWidth) {
                width = screenWidth - x;
            }
            if (y + height >= screenHeight) {
                height = screenHeight - y;
            }
            if (y <= 0) {
                offset -= y * scanlength;
                height += y;
                y = 0;
            }
        }
        try {
            g.drawRGB(rgbData, offset, scanlength, x, y, width, height, processAlpha);
        }
        catch (final Exception ex) {}
    }
    
    static final int GetDisplayColor(final int color) {
        return g.getDisplayColor(color);
    }
    
    static final boolean PlatformRequest(final String url) {
        try {
            return s_application.platformRequest(url);
        }
        catch (final Exception e) {
            Dbg("PlatformRequest.Failed with url " + url + " with exception " + e.getMessage());
            return false;
        }
    }
    
    public static void Vibrate(final int duration) {
        if (duration < 0) {
            Assert(false, "Vibrate.duration is negative");
        }
        try {
            if (m_nextTimeVibrationAllowed < s_game_timeWhenFrameStart) {
                if (GLLibConfig.useFlashLightInsteadOfVibration) {
                    s_display.flashBacklight(duration);
                }
                else {
                    s_display.vibrate(duration);
                }
                m_nextTimeVibrationAllowed = s_game_timeWhenFrameStart + 200L;
            }
        }
        catch (final Exception ex) {}
    }
    
    static int Mem_SetByte(final byte[] dst, int dst_off, final byte src) {
        dst[dst_off++] = src;
        return dst_off;
    }
    
    static int Mem_SetShort(final byte[] dst, int dst_off, final short src) {
        dst[dst_off++] = (byte)(src & 0xFF);
        dst[dst_off++] = (byte)(src >>> 8 & 0xFF);
        return dst_off;
    }
    
    static int Mem_SetInt(final byte[] dst, int dst_off, final int src) {
        dst[dst_off++] = (byte)(src & 0xFF);
        dst[dst_off++] = (byte)(src >>> 8 & 0xFF);
        dst[dst_off++] = (byte)(src >>> 16 & 0xFF);
        dst[dst_off++] = (byte)(src >>> 24 & 0xFF);
        return dst_off;
    }
    
    static int Mem_SetLong(final byte[] dst, int dst_off, final long src) {
        dst[dst_off++] = (byte)(src & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 8 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 16 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 24 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 32 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 40 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 48 & 0xFFL);
        dst[dst_off++] = (byte)(src >>> 56 & 0xFFL);
        return dst_off;
    }
    
    static byte Mem_GetByte(final byte[] src, final int src_off) {
        return src[src_off];
    }
    
    static short Mem_GetShort(final byte[] src, int src_off) {
        return (short)((src[src_off++] & 0xFF) | (src[src_off++] & 0xFF) << 8);
    }
    
    static int Mem_GetInt(final byte[] src, int src_off) {
        return (src[src_off++] & 0xFF) | (src[src_off++] & 0xFF) << 8 | (src[src_off++] & 0xFF) << 16 | (src[src_off++] & 0xFF) << 24;
    }
    
    static long Mem_GetLong(final byte[] src, int src_off) {
        return (long)(src[src_off++] & 0xFF) | (long)(src[src_off++] & 0xFF) << 8 | (long)(src[src_off++] & 0xFF) << 16 | (long)(src[src_off++] & 0xFF) << 24 | (long)(src[src_off++] & 0xFF) << 32 | (long)(src[src_off++] & 0xFF) << 40 | (long)(src[src_off++] & 0xFF) << 48 | (long)(src[src_off++] & 0xFF) << 56;
    }
    
    static void Mem_ArrayCopy(final Object src, final int src_position, final Object dst, final int dst_position, final int length) throws Exception {
        System.arraycopy(src, src_position, dst, dst_position, length);
    }
    
    static int Mem_SetArray(final byte[] dst, final int dst_off, final byte[] src) throws Exception {
        Mem_ArrayCopy(src, 0, dst, dst_off, src.length);
        return dst_off + src.length;
    }
    
    static int Mem_GetArray(final byte[] src, final int src_off, final byte[] dst) throws Exception {
        Mem_ArrayCopy(src, src_off, dst, 0, dst.length);
        return src_off + dst.length;
    }
    
    static Object Mem_ReadArray(final InputStream is) {
        if (is == null) {
            Assert(false, "Mem_ReadArray.is is null");
        }
        Object array = null;
        try {
            final int ID = Stream_Read(is);
            final int dataPadding = ID >> 4;
            int type = ID & 0x7;
            int nbComponent;
            if ((ID & 0x8) != 0x0) {
                nbComponent = Stream_Read16(is);
            }
            else {
                nbComponent = Stream_Read(is);
            }
            switch (type) {
                case 0: {
                    final byte[] array2 = new byte[nbComponent];
                    for (int i = 0; i < nbComponent; ++i) {
                        array2[i] = (byte)Stream_Read(is);
                    }
                    array = array2;
                    break;
                }
                case 1: {
                    final short[] array3 = new short[nbComponent];
                    if (dataPadding == 0) {
                        for (int i = 0; i < nbComponent; ++i) {
                            array3[i] = (byte)Stream_Read(is);
                        }
                    }
                    else {
                        for (int i = 0; i < nbComponent; ++i) {
                            array3[i] = (short)Stream_Read16(is);
                        }
                    }
                    array = array3;
                    break;
                }
                case 2: {
                    final int[] array4 = new int[nbComponent];
                    if (dataPadding == 0) {
                        for (int i = 0; i < nbComponent; ++i) {
                            array4[i] = (byte)Stream_Read(is);
                        }
                    }
                    else if (dataPadding == 1) {
                        for (int i = 0; i < nbComponent; ++i) {
                            array4[i] = (short)Stream_Read16(is);
                        }
                    }
                    else {
                        for (int i = 0; i < nbComponent; ++i) {
                            array4[i] = Stream_Read32(is);
                        }
                    }
                    array = array4;
                    break;
                }
                default: {
                    type &= 0x3;
                    Object[] genArray = null;
                    switch (type) {
                        case 0: {
                            if (dataPadding == 2) {
                                final byte[][] arrayB = new byte[nbComponent][];
                                genArray = arrayB;
                                break;
                            }
                            final byte[][][] arrayB2 = new byte[nbComponent][][];
                            genArray = arrayB2;
                            break;
                        }
                        case 1: {
                            if (dataPadding == 2) {
                                final short[][] arrayS = new short[nbComponent][];
                                genArray = arrayS;
                                break;
                            }
                            final short[][][] arrayS2 = new short[nbComponent][][];
                            genArray = arrayS2;
                            break;
                        }
                        default: {
                            if (dataPadding == 2) {
                                final int[][] arrayI = new int[nbComponent][];
                                genArray = arrayI;
                                break;
                            }
                            final int[][][] arrayI2 = new int[nbComponent][][];
                            genArray = arrayI2;
                            break;
                        }
                    }
                    for (int j = 0; j < nbComponent; ++j) {
                        genArray[j] = Mem_ReadArray(is);
                    }
                    array = genArray;
                    break;
                }
            }
        }
        catch (final Exception e) {
            Assert(false, "Mem_ReadArray.IO error");
        }
        return array;
    }
    
    static int Stream_Read(final InputStream is) throws Exception {
        final int read = is.read();
        if (read >= 0) {
            ++Stream_readOffset;
        }
        return read;
    }
    
    static int Stream_Read16(final InputStream is) throws Exception {
        return (Stream_Read(is) & 0xFF) | (Stream_Read(is) & 0xFF) << 8;
    }
    
    static int Stream_Read32(final InputStream is) throws Exception {
        return (Stream_Read(is) & 0xFF) | (Stream_Read(is) & 0xFF) << 8 | ((Stream_Read(is) & 0xFF) << 16 | (Stream_Read(is) & 0xFF) << 24);
    }
    
    static int Stream_ReadFully(final InputStream is, final byte[] array, final int offset, final int length) {
        if (array == null) {
            Assert(false, "Stream_ReadFully.array is null");
        }
        if (offset < 0) {
            Assert(false, "Stream_ReadFully.offset is negative");
        }
        if (length < 0) {
            Assert(false, "Stream_ReadFully.length is negative");
        }
        if (offset + length > array.length) {
            Assert(false, "Stream_ReadFully.offset+length is bigger than array size");
        }
        int off = offset;
        int len = length;
        int read = 0;
        try {
            while (len > 0) {
                read = is.read(array, off, len);
                if (read < 0) {
                    Assert(false, "Pack_ReadFully.EOF");
                }
                len -= read;
                off += read;
            }
        }
        catch (final Exception e) {
            Assert(false, "Stream_ReadFully.IO exception occured");
        }
        Stream_readOffset += length;
        return length;
    }
    
    int Text_GetPhoneDefaultLangage() {
        try {
            String lang = System.getProperty("microedition.locale");
            if (lang == null) {
                return 0;
            }
            lang = lang.toUpperCase();
            if (lang.indexOf(StrEN) >= 0) {
                return 0;
            }
            if (lang.indexOf(StrDE) >= 0) {
                return 1;
            }
            if (lang.indexOf(StrFR) >= 0) {
                return 2;
            }
            if (lang.indexOf(StrIT) >= 0) {
                return 3;
            }
            if (lang.indexOf(StrES) >= 0) {
                return 4;
            }
            if (lang.indexOf(StrBR) >= 0) {
                return 5;
            }
            if (lang.indexOf(StrPT) >= 0) {
                return 6;
            }
            if (lang.indexOf("JA") >= 0) {
                return 7;
            }
            if (lang.indexOf(StrJP) >= 0) {
                return 7;
            }
            if (lang.indexOf("ZH") >= 0) {
                return 8;
            }
            if (lang.indexOf(StrCN) >= 0) {
                return 8;
            }
            if (lang.indexOf("KO") >= 0) {
                return 9;
            }
            if (lang.indexOf("KP") >= 0) {
                return 9;
            }
            if (lang.indexOf(StrKR) >= 0) {
                return 9;
            }
            if (lang.indexOf(StrRU) >= 0) {
                return 10;
            }
            if (lang.indexOf(StrPL) >= 0) {
                return 12;
            }
            if (lang.indexOf(StrTR) >= 0) {
                return 11;
            }
            if (lang.indexOf(StrCZ) >= 0) {
                return 13;
            }
        }
        catch (final Exception ex) {}
        return 0;
    }
    
    String Text_GetLanguageAsString(final int languageCode) {
        switch (languageCode) {
            case 0: {
                return StrEN;
            }
            case 1: {
                return StrDE;
            }
            case 2: {
                return StrFR;
            }
            case 3: {
                return StrIT;
            }
            case 4: {
                return StrES;
            }
            case 5: {
                return StrBR;
            }
            case 6: {
                return StrPT;
            }
            case 7: {
                return StrJP;
            }
            case 8: {
                return StrCN;
            }
            case 9: {
                return StrKR;
            }
            case 10: {
                return StrRU;
            }
            case 12: {
                return StrPL;
            }
            case 11: {
                return StrTR;
            }
            case 13: {
                return StrCZ;
            }
            default: {
                return null;
            }
        }
    }
    
    private static int Text_LoadTextFromStream(final InputStream is) {
        try {
            text_nbString = Stream_Read32(is);
            text_arrayOffset = new int[text_nbString + 1];
            for (int i = 1; i < text_nbString + 1; ++i) {
                text_arrayOffset[i] = Stream_Read32(is);
            }
            Stream_ReadFully(is, text_array = new byte[text_arrayOffset[text_nbString]], 0, text_array.length);
        }
        catch (final Exception ex) {}
        return text_array.length + (text_nbString + 1 << 2);
    }
    
    static void Text_LoadTextFromPack(final String filename, final int index) {
        Text_FreeAll();
        Pack_Open(filename);
        Pack_PositionAtData(index);
        if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataIsCompress) {
            byte[] data = Pack_ReadData(index);
            ByteArrayInputStream bis = new ByteArrayInputStream(data);
            Text_LoadTextFromStream(bis);
            bis = null;
            data = null;
        }
        else {
            Text_LoadTextFromStream(s_pack_is);
        }
        Pack_Close();
        if (GLLibConfig.text_useStringCache) {
            Text_BuildStringCache();
        }
    }
    
    static void Text_LoadTextFromPack(final String filename, final int index1, final int index2) {
        Text_FreeAll();
        Pack_Open(filename);
        Pack_PositionAtData(index1);
        if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataIsCompress) {
            final ByteArrayInputStream bis = new ByteArrayInputStream(Pack_ReadData(index1));
            Text_LoadTextFromStream(bis);
        }
        else {
            s_pack_curOffset += Text_LoadTextFromStream(s_pack_is);
        }
        final int nbString1 = text_nbString;
        final int[] arrayOffset1 = text_arrayOffset;
        final byte[] arrayText1 = text_array;
        Text_FreeAll();
        Pack_PositionAtData(index2);
        if (GLLibConfig.pack_supportLZMADecompression && s_pack_lastDataIsCompress) {
            final ByteArrayInputStream bis2 = new ByteArrayInputStream(Pack_ReadData(index2));
            Text_LoadTextFromStream(bis2);
        }
        else {
            s_pack_curOffset += Text_LoadTextFromStream(s_pack_is);
        }
        final int nbString2 = text_nbString;
        final int[] arrayOffset2 = text_arrayOffset;
        final byte[] arrayText2 = text_array;
        for (int i = 1; i < nbString2 + 1; ++i) {
            final int[] array = arrayOffset2;
            final int n = i;
            array[n] += arrayOffset1[nbString1];
        }
        Text_FreeAll();
        Pack_Close();
        text_nbString = nbString1 + nbString2;
        System.arraycopy(arrayOffset1, 0, text_arrayOffset = new int[text_nbString + 1], 0, arrayOffset1.length);
        System.arraycopy(arrayOffset2, 1, text_arrayOffset, arrayOffset1.length, arrayOffset2.length - 1);
        System.arraycopy(arrayText1, 0, text_array = new byte[text_arrayOffset[text_nbString]], 0, arrayText1.length);
        System.arraycopy(arrayText2, 0, text_array, arrayText1.length, arrayText2.length);
        if (GLLibConfig.text_useStringCache) {
            Text_BuildStringCache();
        }
    }
    
    static final void Text_SetEncoding(final String encoding) {
        text_encoding = encoding;
    }
    
    static String Text_FromUTF8(final byte[] src, final int offset, final int len) {
        final char[] buf = new char[len];
        int d = 0;
        int s = offset;
        while (s < offset + len) {
            if ((src[s] & 0x80) == 0x0) {
                buf[d++] = (char)src[s++];
            }
            else if ((src[s] & 0xC0) == 0xC0 && s + 1 < offset + len && (src[s + 1] & 0xC0) == 0x80) {
                buf[d++] = (char)((src[s] & 0x1F) << 6 | (src[s + 1] & 0x3F));
                s += 2;
            }
            else {
                if ((src[s] & 0xE0) != 0xE0 || s + 2 >= offset + len || (src[s + 1] & 0xC0) != 0x80 || (src[s + 2] & 0xC0) != 0x80) {
                    return "";
                }
                buf[d++] = (char)((src[s] & 0xF) << 12 | (src[s + 1] & 0x3F) << 6 | (src[s + 2] & 0x3F));
                s += 3;
            }
        }
        return new String(buf, 0, d);
    }
    
    static String Text_GetString(final int index) {
        if (text_encoding == null) {
            Assert(false, "Text_GetString.current text encoding is not set, use Text_SetEncoding()");
        }
        if (GLLibConfig.text_useStringCache && text_stringCacheArray != null) {
            return text_stringCacheArray[index];
        }
        try {
            final int l = text_arrayOffset[index + 1] - text_arrayOffset[index];
            if (l == 0) {
                return null;
            }
            if (!GLLibConfig.text_useInternalUTF8Converter) {
                return new String(text_array, text_arrayOffset[index], l, text_encoding);
            }
            if (!text_encoding.equals("UTF-8")) {
                return new String(text_array, text_arrayOffset[index], l, text_encoding);
            }
            return Text_FromUTF8(text_array, text_arrayOffset[index], l);
        }
        catch (final Exception e) {
            Assert(false, "Text_GetString.unable to create string, might try another encoding." + e);
            return null;
        }
    }
    
    static final int Text_GetNbString() {
        return text_nbString;
    }
    
    static void Text_BuildStringCache() {
        int size = 0;
        final String[] text = new String[text_nbString];
        for (int i = 0; i < text_nbString; ++i) {
            text[i] = Text_GetString(i);
            if (text[i] != null) {
                size += text[i].length();
            }
        }
        text_stringCacheArray = text;
        text_arrayOffset = null;
        text_array = null;
        Gc();
        size *= 2;
        if (size > 15360) {
            Warning("you are caching " + Text_GetNbString() + " string, this comsume " + size + " byte of memory, you may consider dividing your text in smaller text package");
        }
    }
    
    static void Text_FreeAll() {
        if (text_stringCacheArray != null) {
            for (int i = 0; i < text_nbString; ++i) {
                text_stringCacheArray[i] = null;
            }
            text_stringCacheArray = null;
        }
        text_arrayOffset = null;
        text_array = null;
        text_nbString = 0;
    }
    
    private static void Rms_Close() {
        if (s_rs == null) {
            return;
        }
        try {
            s_rs.closeRecordStore();
        }
        catch (final RecordStoreException e) {
            Dbg("ERROR! Failed closing RMS: " + e);
        }
        s_rs = null;
    }
    
    private static void Rms_Open(final String strName) throws RecordStoreException {
        if (GLLibConfig.rms_useSharing && s_rms_vendor != null && s_rms_midletName != null) {
            Dbg(" Open recordstore with name : " + strName + ", vendor : " + s_rms_vendor + ", suite : " + s_rms_midletName);
            s_rs = RecordStore.openRecordStore(strName, s_rms_vendor, s_rms_midletName);
        }
        else {
            Dbg(" Open recordstore : " + strName);
            s_rs = RecordStore.openRecordStore(strName, true);
        }
    }
    
    static byte[] Rms_Read(final String strName) {
        byte[] data = null;
        try {
            Rms_Open(strName);
            if (s_rs.getNumRecords() > 0) {
                data = s_rs.getRecord(1);
            }
        }
        catch (final RecordStoreException e) {
            Dbg("ERROR! Failed reading from RMS: " + e);
            data = null;
        }
        Rms_Close();
        return data;
    }
    
    static void Rms_Write(final String strName, final byte[] data) {
        try {
            Rms_Open(strName);
            if (s_rs.getNumRecords() > 0) {
                s_rs.setRecord(1, data, 0, data.length);
            }
            else {
                s_rs.addRecord(data, 0, data.length);
            }
        }
        catch (final RecordStoreException e) {
            Dbg("ERROR! Failed writing into RMS: " + e);
        }
        Rms_Close();
    }
    
    private static InputStream GetRmsInputStream(final String strName) {
        s_rms_buffer = null;
        try {
            s_rms_buffer = Rms_Read(strName);
        }
        catch (final Exception e) {
            Dbg("   Exception while reading from rms : " + strName);
        }
        if (s_rms_buffer != null) {
            return new ByteArrayInputStream(s_rms_buffer);
        }
        return null;
    }
    
    static void InitSharedRms(final String strVendor, final String strMidletName) {
        s_rms_vendor = strVendor;
        s_rms_midletName = strMidletName;
    }
    
    static void Rms_WriteShared(final String strName, final String strVendor, final String strMidletName, final byte[] data) {
        InitSharedRms(strVendor, strMidletName);
        Rms_Write(strName, data);
        InitSharedRms(null, null);
    }
    
    static byte[] Rms_ReadShared(final String strName, final String strVendor, final String strMidletName) {
        InitSharedRms(strVendor, strMidletName);
        final byte[] data = Rms_Read(strName);
        InitSharedRms(null, null);
        return data;
    }
    
    static void Pack_OpenShared(final String strName, final String strVendor, final String strMidletName) throws Exception {
        InitSharedRms(strVendor, strMidletName);
        Pack_Open(strName);
    }
    
    static void Pack_CloseShared() throws Exception {
        InitSharedRms(null, null);
        Pack_Close();
    }
    
    static void SavePack(final String packName, final String rmsName) {
        final int skipBufferSize = 1024;
        byte[] buffer = new byte[skipBufferSize];
        try {
            InputStream is = s_gllib_instance.GetResourceAsStream(packName);
            int size = 0;
            for (int len = is.read(buffer, 0, skipBufferSize); len > 0; len = is.read(buffer, 0, skipBufferSize)) {
                size += len;
            }
            is.close();
            buffer = new byte[size];
            is = s_gllib_instance.GetResourceAsStream(packName);
            int off = 0;
            while (size > 0) {
                final int len = is.read(buffer, off, size);
                off += len;
                size -= len;
            }
            is.close();
            Rms_Write(rmsName, buffer);
        }
        catch (final Exception e) {
            Dbg(" SavePack exception for pack : " + packName + " into rms name : " + rmsName);
        }
    }
    
    static void Profiler_Start() {
        if (s_profiler_eventNames == null) {
            s_profiler_eventNames = new String[200];
            s_profiler_eventBegins = new long[200];
            s_profiler_eventEnds = new long[200];
            s_profiler_eventDepths = new short[200];
            s_profiler_eventStack = new short[200];
        }
        s_profiler_eventCount = 0;
        s_profiler_eventStackIndex = 0;
        s_profiler_recording = true;
    }
    
    static void Profiler_End() {
        s_profiler_recording = false;
    }
    
    static void Profiler_Draw() {
        SetColor(0);
        FillRect(0, 0, GetScreenWidth(), s_profiler_eventCount * g.getFont().getHeight());
        SetColor(16777215);
        int i = 0;
        int y = 0;
        while (i < s_profiler_eventCount) {
            g.drawString(s_profiler_eventNames[i], s_profiler_eventDepths[i] * 10, y, 0);
            g.drawString(Long.toString(s_profiler_eventEnds[i] - s_profiler_eventBegins[i]), GetScreenWidth() - 2, y, 24);
            y += g.getFont().getHeight();
            ++i;
        }
    }
    
    static void Profiler_BeginNamedEvent(final String name) {
        if (s_profiler_emulator && System.getProperty("EMU://BeginNamedEvent:" + name) == null) {
            Assert(false, "Failed to call BeginNamedEvent");
        }
        if (s_profiler_recording) {
            if (s_profiler_eventCount >= 200) {
                Assert(false, "Profiler: Too many events " + s_profiler_eventCount);
            }
            s_profiler_eventNames[s_profiler_eventCount] = name;
            s_profiler_eventBegins[s_profiler_eventCount] = GetRealTime();
            s_profiler_eventDepths[s_profiler_eventCount] = (short)s_profiler_eventStackIndex;
            s_profiler_eventStack[s_profiler_eventStackIndex] = (short)s_profiler_eventCount;
            ++s_profiler_eventCount;
            ++s_profiler_eventStackIndex;
        }
    }
    
    static void Profiler_EndNamedEvent() {
        if (s_profiler_emulator && System.getProperty("EMU://EndNamedEvent") == null) {
            Assert(false, "Failed to call EndNamedEvent");
        }
        if (s_profiler_recording) {
            --s_profiler_eventStackIndex;
            if (s_profiler_eventStackIndex < 0 || s_profiler_eventStackIndex >= 200) {
                Assert(false, "Profiler: Begin/End event match problem");
            }
            s_profiler_eventEnds[s_profiler_eventStack[s_profiler_eventStackIndex]] = GetRealTime();
        }
    }
    
    static {
        g = null;
        s_lastPaintGraphics = null;
        s_screenWidth = 0;
        s_screenHeight = 0;
        m_FPSLimiter = 1000 / GLLibConfig.FPSLimiter;
        m_last_key_pressed = -9999;
        s_Math_intersectPoints = new int[2][2];
        Stream_readOffset = 0;
        text_encoding = "UTF-8";
        StrEN = "EN";
        StrDE = "DE";
        StrFR = "FR";
        StrIT = "IT";
        StrES = "ES";
        StrBR = "BR";
        StrPT = "PT";
        StrJP = "JP";
        StrCN = "CN";
        StrKR = "KR";
        StrRU = "RU";
        StrTR = "TR";
        StrPL = "PL";
        StrCZ = "CZ";
        s_profiler_emulator = (System.getProperty("EMU://EndNamedEvent") != null);
    }
}
