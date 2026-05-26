package com.example.notecode.viewmodel;

import com.example.notecode.model.CardType;
import com.example.notecode.model.KnowledgeCard;
import com.example.notecode.repository.KnowledgeRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

    public class SampleDataInitializer {

    public static List<KnowledgeCard> getSampleCards() {
        List<KnowledgeCard> cards = new ArrayList<>();

        cards.add(createCard("Android触摸事件传递流程",
                "请简述 Android 中触摸事件（TouchEvent）的传递流程（从 Activity 到 View）。",
                "事件传递流程：Activity → ViewGroup → View\n\n阶段一：分发，Activity.dispatchTouchEvent()→ ViewGroup.dispatchTouchEvent()\n\n阶段二：拦截（仅viewgroup有）ViewGroup.onInterceptTouchEvent()，返回 true 则拦截，事件不再往下传。\n\n阶段三：处理 View.onTouchEvent()，返回 true 表示处理了事件，事件传递终止；返回 false 则事件回传给上层处理。",
                CardType.INTERVIEW));

        cards.add(createCard("自定义View点击与父View拦截",
                "如果你自定义一个按钮，要求点击时背景变色，松开时恢复，并且要防止父 View 拦截点击事件，你会如何实现？",
                "在自定义 View 的 onTouchEvent()中处理按下/抬起状态，防止父 View 拦截：可以在自定义 View 的 dispatchTouchEvent()或父容器中调用 requestDisallowInterceptTouchEvent(true)，但更常见的做法是在自定义 View 的 onTouchEvent()中返回 true，表示\"我已处理，上层别管了\"。",
                CardType.INTERVIEW));

        cards.add(createCard("Android内存泄漏",
                "什么是内存泄漏？在 Android 中，哪些常见操作容易导致内存泄漏？（至少说出三种）",
                "定义：程序中已不再使用的对象，因为被其他对象错误地持有引用，无法被垃圾回收（GC），导致内存占用持续增长，最终可能引发 OOM。\n\n1.静态变量持有 Activity 引用\n2.匿名内部类/非静态内部类持有外部类引用（如 Handler、Runnable 延迟执行，而外部 Activity 已销毁）\n3.未取消注册监听器/广播（在 Activity 中注册了广播、EventBus 等，但未在 onDestroy()中反注册）\n4.单例模式中直接传入 Activity Context（应使用 Application Context）\n5.资源未关闭（Cursor、File、Stream 等）",
                CardType.INTERVIEW));

        cards.add(createCard("内存泄漏检测工具",
                "如何检测和定位 App 中的内存泄漏？请说出具体工具和步骤",
                "工具：LeakCanary（自动检测） + Android Studio Profiler（手动分析）\n\n步骤：\n1.集成 LeakCanary 库，运行 App 后自动监测并输出泄漏报告。\n2.使用 Profiler 的 Memory 视图，手动操作后触发 GC，然后点击\"Capture heap dump\"获取堆转储文件。\n3.分析堆转储：搜索被重复创建的 Activity 类名（如 MainActivity），查看其引用链（Reference Chain），找到是谁持有了它的引用。\n4.代码审查：根据引用链定位到代码中的静态变量、单例、监听器等，进行修复。",
                CardType.INTERVIEW));

        cards.add(createCard("Service启动方式区别",
                "Service 的两种启动方式（startService()和 bindService()）有什么区别？它们的生命周期有何不同？",
                "startService()：启动后 Service 独立运行，生命周期与启动组件无关，需显式调用 stopSelf()或 stopService()停止。\n\nbindService()：建立组件与 Service 的连接，可调用 Service 的方法。生命周期与绑定组件关联，当所有组件解绑时 Service 会被销毁（除非同时被 startService()启动）。\n\nstartService()：onCreate()→ onStartCommand()→ 运行 → stopSelf()→ onDestroy()\n\nbindService()：onCreate()→ onBind()→ 运行 → onUnbind()→ onDestroy()",
                CardType.INTERVIEW));

        cards.add(createCard("后台下载Service启动方式",
                "如果想让 Service 在后台执行下载任务，并且在下载完成后自动停止，应该用哪种启动方式？为什么",
                "应用 startService() 并在下载完成后调用 stopSelf()。这样可保证下载任务在后台持续执行，不受 Activity 生命周期影响，任务完成后自动停止。若用 bindService()，当 Activity 销毁时下载会中断。",
                CardType.INTERVIEW));

        cards.add(createCard("onDraw中不能创建对象",
                "在自定义 View 的 onDraw()方法中为什么不能创建新对象（如 new Paint()）？",
                "性能问题：onDraw()可能被频繁调用（如动画、滑动），频繁创建对象会触发 GC，导致界面卡顿。\n\n内存抖动：短时间内大量对象创建/销毁，引起内存波动，影响绘制流畅度。\n\n正确做法：在 onDraw()外部（如构造方法）初始化 Paint 等对象，在 onDraw()中复用。",
                CardType.INTERVIEW));

        cards.add(createCard("RecyclerView滑动卡顿优化",
                "如果列表（RecyclerView）滑动时卡顿，你会从哪些方面进行优化？（至少说出三点）",
                "1.减少 onBindViewHolder()的耗时：避免在绑定数据时做复杂计算、图片加载应使用缓存库（Glide/Picasso）。\n2.优化 Item 布局：减少布局层级，用 ConstraintLayout替代多层嵌套；避免过度绘制。\n3.启用 setHasFixedSize(true) 避免因内容变化导致整个列表重新测量。\n4.使用 RecyclerView.setItemViewCacheSize() 增加缓存数量，减少频繁创建 ViewHolder。",
                CardType.INTERVIEW));

        cards.add(createCard("广播的两种类型",
                "广播有哪两种类型？它们的区别是什么？",
                "按注册方式：\n静态广播：在 Manifest 中注册，生命周期与应用一致，可接收系统广播。\n动态广播：代码中注册，需随生命周期手动管理，用于应用内通信。\n\n按发送方式：\n普通广播：所有接收者同时收到，不可拦截。\n有序广播：按优先级顺序传递，可被拦截或修改数据。",
                CardType.INTERVIEW));

        cards.add(createCard("应用内消息传递",
                "如果需要在应用内部传递自定义消息，你会选择哪种广播？为什么？",
                "应用内传递消息，动态注册的本地广播（LocalBroadcastManager）是最佳选择（现在推荐用 LiveData或 EventBus 替代）。因为它安全（仅本应用可接收）、高效（无跨进程开销）。普通系统广播可能被其他应用接收，存在安全风险。",
                CardType.INTERVIEW));

        cards.add(createCard("ANR是什么",
                "什么是 ANR？在什么情况下会触发 ANR？",
                "ANR （Application Not Responding）是\"应用程序无响应\"，当主线程被阻塞超过系统规定时间时触发：\n\n输入事件 5 秒内未响应\n前台服务 5 秒内未完成生命周期\n广播接收器 10 秒内未执行完 onReceive()",
                CardType.INTERVIEW));

        cards.add(createCard("ANR排查思路",
                "如果你在开发时发现 App 偶尔出现 ANR，你会如何排查？（请说出排查思路）",
                "1.获取 /data/anr/traces.txt分析主线程堆栈，定位阻塞点。\n2.检查主线程中是否存在耗时操作（网络、I/O、复杂计算）。\n3.使用 Profiler 监控 CPU、内存，检查是否有锁竞争。\n4.优化策略：将耗时操作移到子线程，用 IdleHandler延迟次要任务，避免主线程等待锁。",
                CardType.INTERVIEW));

        cards.add(createCard("Intent传递数据类型1",
                "Intent 可以传递哪些类型的数据？如果要传递一个自定义对象（如 User类），该怎么做？",
                "支持基本类型、String、数组、Bundle。\n\n传递自定义对象需实现 Parcelable（推荐）或 Serializable接口，并通过 intent.putExtra(\"key\", object)传递。\n\n要把自定义对象放进Intent里传递，通常需要把它转换成字符串，或者让它实现Parcelable或Serializable接口。Parcelable是安卓里推荐的方式，效率更高；Serializable是Java自带的，实现起来更简单。转换之后，用putExtra方法传过去，在接收方再用getXXXExtra方法取出来就行",
                CardType.INTERVIEW));

        cards.add(createCard("startActivity与startActivityForResult",
                "startActivity()和 startActivityForResult()有什么区别？后者的替代方案是什么（针对新版本 Android）？",
                "startActivity()仅启动新页面；\n\nstartActivityForResult()启动并等待返回结果（通过 onActivityResult()接收）。\n\n新版本推荐使用 Activity Result API（registerForActivityResult()），它更灵活且生命周期安全。",
                CardType.INTERVIEW));

        cards.add(createCard("Android数据持久化方案",
                "请列举你知道的 Android 数据持久化方案（至少三种），并简单说明各自适用场景。",
                "1.SharedPreferences：适合简单配置（如用户设置、开关状态）。\n2.文件存储：适合大文件（图片、音频、日志文件）。\n3.SQLite 数据库：适合结构化数据（如聊天记录、交易历史）。\n4.Room：是 SQLite 的 ORM 封装，推荐在项目中使用。\n5.DataStore：新一代异步 KV 存储，用于替代 SharedPreferences。\n6.MMKV：高性能 KV 存储，适用于需要快速读写的场景。",
                CardType.INTERVIEW));

        cards.add(createCard("子线程更新UI方法",
                "在 Android 中，如果在子线程中执行了一段耗时操作（比如下载文件），操作完成后需要更新 UI（如弹出 Toast），有哪几种方法可以实现？请至少说出两种。",
                "方法一：Handler 发送消息到主线程\n方法二：Activity.runOnUiThread()\n方法三：View.post(Runnable)：任何 View 都可以调用 view.post()将 Runnable 投递到主线程执行。\n方法四：LiveData.postValue()：在子线程中调用 LiveData.postValue()，会自动切换到主线程通知观察者。\n方法五：Kotlin 协程：用 withContext(Dispatchers.Main)切换回主线程。",
                CardType.INTERVIEW));

        cards.add(createCard("为什么不能直接更新UI",
                "为什么不能在子线程中直接更新 UI？",
                "根本原因：Android 的 UI 框架不是线程安全的。如果允许多个线程同时修改 UI 组件（如 TextView 的文本），可能导致界面状态混乱、崩溃或数据竞争。\n\n设计机制：Android 采用单线程模型，规定只有主线程（UI 线程）才能操作 UI。子线程只能通过消息传递（Handler）请求主线程更新 UI。",
                CardType.INTERVIEW));

        cards.add(createCard("Activity生命周期",
                "当用户打开 Activity A，然后点击按钮跳转到 Activity B，接着按返回键回到 A，请按顺序写出 A 和 B 经历的生命周期方法。",
                "启动 A：A.onCreate()→ A.onStart()→ A.onResume()\n\nA 跳转 B：A.onPause()→ B.onCreate()→ B.onStart()→ B.onResume()→ A.onStop()\n\nB 返回 A：B.onPause()→ A.onRestart()→ A.onStart()→ A.onResume()→ B.onStop()→ B.onDestroy()",
                CardType.INTERVIEW));

        cards.add(createCard("onPause与onResume执行顺序",
                "在跳转时，A 的 onPause()和 B 的 onResume()哪个先执行？",
                "跳转时，一定是先执行原 Activity 的 onPause()，再执行新 Activity 的 onResume()。\n\n因为系统要保证同一时刻只有一个 Activity 处于 Resumed 状态（拥有焦点）。",
                CardType.INTERVIEW));

        cards.add(createCard("RecyclerView vs ListView",
                "为什么 RecyclerView 比 ListView 性能更好？至少说两点原因。",
                "① 复用机制更完善\nListView：只复用 ItemView，不缓存 ViewHolder。每次 getView()都可能调用 findViewById()，影响性能。\nRecyclerView：通过 RecyclerView.ViewHolder同时复用 ItemView 及其子 View 的引用，避免重复 findViewById()，性能更高。\n\n② 布局与动画解耦\nListView只能实现垂直列表，扩展性差。\nRecyclerView通过 LayoutManager支持线性列表、网格、瀑布流等多种布局；通过 ItemAnimator方便地添加增删动画；通过 ItemDecoration灵活绘制分割线。",
                CardType.INTERVIEW));

        cards.add(createCard("Fragment与Activity通信",
                "Fragment 和 Activity 之间如何通信？请说出至少两种常见方式。",
                "1.接口回调：Fragment 定义接口，宿主 Activity 实现接口，通过 onAttach()绑定。\n2.ViewModel + LiveData/SharedFlow：在 Fragment 和宿主 Activity 之间共享数据（推荐，解耦）。\n3.Fragment Result API（setFragmentResult()）：用于 Fragment 之间或向 Activity 传值。\n4.通过 getActivity()强转类型后调用 Activity 的公共方法（紧密耦合，慎用）。",
                CardType.INTERVIEW));

        cards.add(createCard("getActivity空指针问题",
                "如果在 Fragment 中通过 getActivity()获取宿主 Activity，可能会在什么情况下引发空指针异常？如何避免？",
                "场景：Fragment 在异步任务回调中尝试使用 getActivity()更新 UI，但此时 Activity 已被销毁（如用户退出、屏幕旋转）。\n\n避免：\n1.在异步回调中检查 isAdded()和 getActivity() != null。\n2.使用 viewLifecycleOwner观察 LiveData/Flow，避免在销毁后收到回调。\n3.在 onDestroyView()中取消异步操作。",
                CardType.INTERVIEW));

        cards.add(createCard("==与equals区别",
                "在 Java/Android 中，==和 equals()有什么区别？",
                "==：比较两个对象的内存地址（是否指向同一个对象）。\n\nequals()：默认比较地址（Object 类中的实现），但在 String等类中被重写为比较内容。\n\n比较字符串内容一律用 equals()，不要用 ==（除非明确要比较地址）。",
                CardType.INTERVIEW));

        cards.add(createCard("后台线程网络请求方案",
                "你一般会选择哪种方式在后台线程执行网络请求，并在请求完成后更新 UI？",
                "常用组合是：OkHttp + Retrofit + Coroutines（或 RxJava）。\n\n用 Retrofit声明网络接口，结合 Coroutines的 suspend函数在后台线程执行请求。\n在 ViewModel或 Presenter中启动协程，通过 viewModelScope.launch发起请求。\n通过 LiveData/StateFlow将结果通知给 UI 层，在 Activity/Fragment中观察并更新 UI。",
                CardType.INTERVIEW));

        cards.add(createCard("AsyncTask注意事项",
                "如果使用 AsyncTask，需要注意哪些问题？（提示：内存泄漏、生命周期适配等）",
                "1.内存泄漏：AsyncTask 持有 Activity 引用，若 Activity 销毁而任务未结束，会造成内存泄漏。解决：在 onDestroy()中取消任务。\n2.生命周期适配：屏幕旋转时，Activity 重建会导致 AsyncTask 回调无效（可能更新已销毁的 UI）。解决：结合 ViewModel + LiveData或保留 Fragment。\n3.串行执行：早期版本 AsyncTask 是全局串行执行，可能导致任务阻塞。解决：用 THREAD_POOL_EXECUTOR改为并行。",
                CardType.INTERVIEW));

        cards.add(createCard("SharedPreferences线程问题",
                "在 Android 中，如果多个线程同时读写同一个 SharedPreferences文件，可能会出现什么问题？",
                "虽然 SharedPreferences 的 get/put是线程安全的，但多个线程同时调用 apply()时，由于异步写入顺序不确定，可能导致最终存储的值不符合预期（数据竞争）。此外，在主线程调用 commit()可能因磁盘 I/O 阻塞导致 ANR。",
                CardType.INTERVIEW));

        cards.add(createCard("apply与commit区别",
                "SharedPreferences的 apply()和 commit()方法有什么区别？在什么场景下该用哪个？",
                "commit()：同步写入磁盘，返回写入结果，适合需要确保保存成功的场景（如保存用户关键操作）。\n\napply()：异步写入磁盘，立即返回，适合频繁的 UI 设置保存（如开关状态），避免阻塞主线程。\n\n推荐默认使用 apply()，除非需要同步写入结果。",
                CardType.INTERVIEW));

        cards.add(createCard("Activity Result API",
                "传统的 startActivityForResult()已被弃用，现在 Google 推荐用什么方式在 Activity/Fragment 之间传递结果？",
                "Google 推荐使用 Activity Result API。\n\n步骤：\n1.注册结果回调：在 Activity/Fragment 的初始化阶段（如 onCreate）调用 registerForActivityResult()。\n2.启动目标组件：调用注册返回的 ActivityResultLauncher对象的 launch()方法。\n3.处理返回结果：在回调函数中直接获取返回的数据。",
                CardType.INTERVIEW));

        cards.add(createCard("进程与线程区别",
                "请说明 Android 中的进程和线程有什么区别？一个 App 默认有几个进程？有几个主线程？",
                "进程是资源分配的基本单位，每个 App 默认运行在一个主进程中。\n\n线程是进程内的执行单元，一个进程有且只有一个主线程（UI 线程），负责界面渲染和事件处理，但可创建多个子线程执行耗时任务。",
                CardType.INTERVIEW));

        cards.add(createCard("ViewModel 核心知识点",
                "ViewModel 是什么？",
                "官方定义：ViewModel类旨在以生命周期感知的方式存储和管理界面相关的数据\n\n通俗理解：它是数据的保管员，负责为界面（Activity/Fragment）准备数据，并在配置更改（如屏幕旋转）时保留数据，避免数据丢失。",
                CardType.INTERVIEW));
        cards.add(createCard("ViewModel 核心知识点",
                "ViewModel 为什么能在屏幕旋转后保留数据？",
                "因为 ViewModel 的实例存储在 ViewModelStore中，而 ViewModelStore由 ComponentActivity（AppCompatActivity 的父类）持有。屏幕旋转时 Activity 实例被销毁，但 ViewModelStore会被保留并传递给新的 Activity 实例",
                CardType.INTERVIEW));
        cards.add(createCard("ViewModel 核心知识点",
                "在 ViewModel 中可以直接持有 Context 吗？",
                "不推荐，因为 ViewModel 生命周期可能比 Activity 长，持有 Activity Context 会导致内存泄漏。\n\n如果需要 Context，应使用 AndroidViewModel（内部持有 Application Context）",
                CardType.INTERVIEW));
        cards.add(createCard("四种引用类型",
                "弱引用和强引用的区别。",
                "核心区别：对象被 GC 回收的时机和垃圾回收器对它们的处理策略不同\n\n强引用 (Strong Reference)：我们平时写的普通对象引用就是强引用（例如：Object obj = new Object();）。\n\n特点：只要强引用存在，垃圾回收器（GC）就永远不会回收这个对象，哪怕内存不足（OOM）了，宁可抛 OutOfMemoryError异常，也不会回收它。\n\n弱引用：\n\n特点：被弱引用关联的对象，在下一次垃圾回收发生时，无论当前内存是否充足，都会被回收掉。\n\n在 Android 开发中，弱引用最重要的用途是防止内存泄漏。最典型的例子就是解决 Handler 内存泄漏问题：我们通常会把 Handler 声明为静态内部类，并让它通过一个弱引用来持有外部 Activity 的实例。这样，当 Activity 需要被销毁时，就不会因为被 Handler 强引用而无法被回收。",
                CardType.INTERVIEW));
        cards.add(createCard("四种引用类型",
                "请你介绍一下四种引用类型（强引用、软引用、弱引用、虚引用）",
                "强引用：就是普通的 Object obj = new Object()。只要强引用还在，对象就永远不会被回收\n\n软引用：通过 SoftReference实现。它关联的对象，在系统内存不足，即将发生 OOM 之前，会被 GC 回收。所以它非常适合用来做缓存，比如图片缓存，内存够时就留着加速，不够时就自动清理。\n\n弱引用：通过 WeakReference实现。它比软引用更弱，只要发生垃圾回收，无论内存是否充足，这个对象都会被回收。在 Android 开发中，我们主要用它来防止内存泄漏，比如在 Handler中弱引用 Activity，这样 Activity销毁时就不会因为被 Handler持有而无法回收。\n\n虚引用：最弱，通过 PhantomReference实现，而且无法通过它拿到对象。它唯一的作用是让我们能在对象被回收时收到一个系统通知，通常用于一些需要精准控制内存释放的场景，比如管理 NIO 的堆外内存。",
                CardType.INTERVIEW));
        cards.add(createCard("四种引用类型",
                "软引用和弱引用又有什么区别？",
                "软引用和弱引用都不会阻止回收，但回收时机不同。软引用关联的对象，只在内存不足，即将发生 OOM 之前才会被回收，因此适合做缓存。而弱引用关联的对象，只要发生 GC，就一定会被回收，不管内存是否充足，所以它更常用于防止内存泄漏这种需要“及时清理”的场景",
                CardType.INTERVIEW));
        cards.add(createCard("Intent传递数据类型1",
                "Intent 可以传递哪些类型的数据？如果要传递一个自定义对象（如 User类），该怎么做？",
                "支持基本类型、String、数组、Bundle。\n\n传递自定义对象需实现 Parcelable（推荐）或 Serializable接口，并通过 intent.putExtra(\"key\", object)传递。\n\n要把自定义对象放进Intent里传递，通常需要把它转换成字符串，或者让它实现Parcelable或Serializable接口。Parcelable是安卓里推荐的方式，效率更高；Serializable是Java自带的，实现起来更简单。转换之后，用putExtra方法传过去，在接收方再用getXXXExtra方法取出来就行",
                CardType.INTERVIEW));
        cards.add(createCard("Fragment",
                "当一个Activity里同时有好几个Fragment的时候，它们之间是怎么互相通信的呢？\n",
                "Fragment之间不能直接通信,Fragment 之间应该相互独立，通过宿主或共享数据源通信，而不是直接相互调用\n\n 方法一. ViewModel + LiveData:核心：共享一个 ViewModel 实例，通过 LiveData/StateFlow 通信。\n\n 方法二. Activity 中转:核心：Fragment 通过 requireActivity()获取宿主 Activity 进行调用。\n\n方法三. Fragment Result API（替代旧的 setTargetFragment）:通过 FragmentManager 传递结果，适合启动一个 Fragment 并等待返回结果。\n\n方法四：接口回调（传统但仍有价值）\n" +
                        "\n" +
                        "核心：定义接口，由 Activity 实现，Fragment 通过 Activity 调用。",
                CardType.INTERVIEW));
        cards.add(createCard("Android 的线程间通信机制",
                "Handler、Looper和MessageQueue这三个东西之间是什么关系吗？它们在Handler的工作流程里各自扮演什么角色呢？",
                "Handler:消息的发送者和处理者职责：发送消息（sendMessage()）或任务（post(Runnable)）,处理消息（handleMessage()）特点：每个 Handler 都关联一个特定线程的 Looper\n\nMessageQueue:消息的存储队列,职责:以单链表结构存储 Message,按when（执行时间）排序，实现延迟消息,入队（enqueueMessage()）和出队（next()）,特点：一个线程只有一个 MessageQueue\n\nLooper:消息的调度中枢,职责:不断从 MessageQueue 取出消息（loop()循环）,将消息分发给对应的 Handler 处理,管理线程的消息循环,特点：一个线程只有一个 Looper（通过 ThreadLocal 保证),主线程的 Looper 由系统自动创建,子线程需手动调用 Looper.prepare()和 Looper.loop()",
                CardType.INTERVIEW));
        cards.add(createCard("RecyclerView组件",
                "RecyclerView是什么？",
                "RecyclerView 是 Android 中用于大量数据展示的灵活控件，专门用来展示大量数据\n\n核心四件套：\n\nLayoutManager:决定 item 的排列方式\n\nAdapter:负责数据与界面绑定\n\nViewHolder:缓存 item 中的控件引用\n\nItemDecoration:负责 item 的分割线/装饰",
                CardType.INTERVIEW));
        cards.add(createCard("RecyclerView组件的adapter",
                "RecyclerView要想正常工作，通常需要搭配一个叫Adapter的东西。你知道Adapter是干什么用的吗？",
                "Adapter的核心作用，就是把数据和列表的每一项关联起来。它就像一个桥梁，一头连着数据源，另一头连着RecyclerView要显示的列表项。它的工作流程一般是这样的：首先，它会根据数据源的大小，确定要创建多少个列表项。然后，针对每一个位置，它会调用一个叫onBindViewHolder的方法，在这个方法里，它会把对应位置的数据填充到列表项的视图上。Adapter是专门用来处理数据和列表显示关系的。",
                CardType.INTERVIEW));
        cards.add(createCard("Fragment中的FragmentTransaction",
                "FragmentTransaction是什么？",
                "FragmentTransaction 是 Android 中用于对 Fragment 进行增、删、替、隐、显等操作的事务管理器。所有 Fragment 的动态操作都必须通过它来执行。\n\n核心方法：1.add：添加一个 Fragment，不会移除已有 Fragment\n\n2.replace:移除容器中所有 Fragment，再添加新 Fragment\n\n3.remove:移除指定 Fragment。\n\n4.hide(fragment) / show(fragment):隐藏/显示（不改变生命周期状态）保留状态但暂时不可见\n\n5.attach(fragment) / detach(fragment):分离/重新附加（会触发 onDestroyView/onCreateView）\n\n6.addToBackStack:将这次事务加入返回栈",
                CardType.INTERVIEW));
        cards.add(createCard("AsyncTask",
                "介绍一下AsyncTask",
                "用于在后台线程执行耗时操作，然后在主线程更新 UI。",
                CardType.INTERVIEW));
        cards.add(createCard("ThreadPoolExecutor",
                "介绍一下ThreadPoolExecutor",
                "ThreadPoolExecutor 是 Java 中灵活配置的线程池实现，Android 中也完全适用。它解决了频繁创建/销毁线程带来的性能开销，并提供任务排队、线程复用、饱和策略等能力。\n\n核心参数：\n\n1.corePoolSize:核心线程，即使空闲也会保留\n\n2.maximumPoolSize:最大线程数\n\n3.keepAliveTime:临时线程空闲多久后销毁\n\n4.workQueue:等待队列，任务超过核心线程数时排队\n\n5.threadFactory:可自定义线程名、优先级\n\n6.handler:任务被拒绝时如何处理",
                CardType.INTERVIEW));
        cards.add(createCard("Room数据库",
                "介绍一下Room数据库",
                "Room 是 Android 官方推荐的SQLite 对象关系映射(ORM)库，属于 Jetpack 组件之一。它在 SQLite 之上提供了一层抽象，让开发者用起来更简单、更安全。\n\n它主要有三个核心部分：\n\n1.Entity，用来定义数据表的结构；\n\n2.DAO，也就是数据访问对象，用来写具体的增删改查操作；\n\n3.Database，是整个数据库的入口。用Room的话，就不用自己写那么多繁琐的SQL语句了，而且它还能在编译的时候就检查出SQL语法错误，大大减少了出错的可能。",
                CardType.INTERVIEW));
        cards.add(createCard("LiveData",
                "介绍一下LiveData",
                "LiveData 是 Android Jetpack 中的一个可观察的数据持有者类，具有生命周期感知能力。它只会将数据更新发送给处于活跃状态（STARTED 或 RESUMED）的观察者。\n\n核心特性:\n\n1.生命周期感知:只更新活跃状态的观察者，自动管理订阅/取消.\n\n2.避免内存泄漏:Activity/Fragment 销毁时自动清除观察者\n\n3.自动 UI 更新:\t数据变化时自动刷新可见界面\n\n4.无崩溃风险:不会因为 Activity 销毁后更新 UI 而崩溃\n\n5.数据版本管理:新观察者会立即收到最新数据",
                CardType.INTERVIEW)
        );
        cards.add(createCard("DataBinding",
                "是什么",
                "DataBinding 是 Android Jetpack 中的一个数据绑定库，允许你使用声明式格式将布局中的 UI 组件与数据源（ViewModel、LiveData、普通对象等）绑定，减少模板代码,简单来说，无需 findViewById，直接用 XML 布局中的表达式把数据和 UI 绑在一起，数据变化时 UI 自动更新。",
                CardType.INTERVIEW));
        cards.add(createCard("MVVM",
                "什么是MVVM",
                "MVVM是一种软件架构设计模式,它的名字由三个部分组成：Model、View和ViewModel。你可以把它们想象成一个团队里的不同角色。Model就是负责处理数据和业务逻辑的后端人员；View是负责展示界面、和用户打交道的UI设计师；而ViewModel呢，就是连接前两者的桥梁，它从Model那里拿到数据，然后准备好给View去显示。这样做的好处是，各个部分的职责特别清楚，互不干扰，代码也就更好维护和测试了。",
                CardType.INTERVIEW));
        cards.add(createCard("Repository",
                "Repository是什么",
                "Repository 是 Android MVVM 架构中的数据仓库层，负责从多个数据源（网络、本地数据库、缓存、SharedPreferences 等）获取数据，并对上层（ViewModel）屏蔽数据来源的细节。\n\n核心职责:\n\n1.数据源管理:协调本地数据库、网络 API、内存缓存等多个数据源\n\n2.数据获取策略:决定先取缓存、还是强制网络刷新\n\n3.数据转换:将不同数据源的数据统一成 Domain 模型\n\n4.单一信任源:确保数据一致性\n\n5.缓存控制:管理内存缓存、磁盘缓存的过期和刷新",
                CardType.INTERVIEW
        ));
        cards.add(createCard("WorkManager",
                "WorkManager的作用",
                "门用来安排后台任务的“调度员”。它的主要作用就是帮你管理那些不需要马上执行，但又必须完成的任务，比如上传日志、同步数据之类的。它会根据手机的电量、网络状况这些条件，自动选择最合适的时机去执行这些任务，而且还能保证任务一定会被执行，就算应用被关掉了也没关系。用它来管理后台任务，既省心又高效。",
                CardType.INTERVIEW));
        cards.add(createCard("Navigation Component",
                "Navigation Component的作用",
                "Navigation Component 是 Android Jetpack 中的一个应用内导航框架，用于管理 Fragment/Activity 之间的跳转、返回栈、转场动画和数据传递。它把应用内的所有页面路径可视化成一个“导航图”，让你用声明式的方式定义和处理导航。",
                CardType.INTERVIEW));
        cards.add(createCard("Paging Library",
                "Paging Library的作用",
                "Paging Library是安卓Jetpack组件库里的一个，专门用来处理分页加载数据的，Paging Library就可以帮你实现分批加载，每次只加载当前屏幕上能看到的数据，当用户滑动屏幕时，再自动加载下一页。这样既节省了内存，又提升了用户体验，用起来特别方便。",
                CardType.INTERVIEW));
        cards.add(createCard("Deep Link",
                "Deep Link是什么",
                "Deep Link 是 Android 中的一种应用链接技术，允许用户通过点击链接（URL）直接跳转到应用内的指定页面，而不是打开网页或进入应用首页。如果应用未安装，可以引导用户去应用商店下载。",
                CardType.INTERVIEW));
        cards.add(createCard("App Links ",
                "App Links 是什么",
                "App Links 是一种特殊的 Deep Link，它使用 http/https 协议，并通过数字资产验证来证明网站与应用的归属关系，从而让应用直接打开链接，不再弹出系统选择器弹窗。",
                CardType.INTERVIEW));
        cards.add(createCard("Dynamic Feature Module",
                "Dynamic Feature Module是什么",
                "Dynamic Feature Module 是 Google Play 基于 Android App Bundle (AAB) 提供的一项高级分发功能。它允许你将应用中的某些功能（代码、资源甚至原生库）拆分到独立的模块中，让这些模块在用户需要时按需下载，而不是在首次安装时全部加载。",
                CardType.INTERVIEW));
        cards.add(createCard("Instant App",
                "Instant App是什么",
                "Instant App 是 Google 推出的一项技术,让用户无需安装就能直接运行原生应用。它就像应用的“试玩版”或“轻量版”,点击链接即可秒开,用完即走。",
                CardType.INTERVIEW));
        cards.add(createCard("JAVA基础1",
                "抽象类与接口的区别?",
                "定义：抽象类用abstract关键字来审美，接口使用interface关键字来声明\n\n变量：抽象类可以有成员变量（任意类型），接口只能是 public static final常量\n\n抽象类有构造器但是不能实例化，接口没有构造器\n\n抽象类是单继承的，一个类只能继承一个抽象类，接口可以多实现，一个类实现多个接口\n\n抽象类的修饰访问符可以是任意修饰符，而接口默认是public\n\n抽象类是为了代码复用，接口是为了定义契约。",
                CardType.INTERVIEW));
        cards.add(createCard("JAVA基础2",
                "谈谈List,Set,Map的区别?",
                "List有序可重复\n\nSet无序不重复\n\nMap键值对存储",
                CardType.INTERVIEW));
        cards.add(createCard("线程状态",
                "谈谈线程的几种状态？",
                "1. NEW（新建状态）：线程对象被创建，但还未调用start()方法。\n\n2. RUNNABLE（可运行状态）：调用start()方法后，线程进入可运行状态。\n\n3. BLOCKED（阻塞状态）：线程在等待获取同步锁时进入阻塞状态。\n\n4. WAITING（无限期等待）：线程等待其他线程的通知或中断，没有超时时间。\n\n5.TIMED_WAITING（限时等待）:线程等待一段时间，有超时时间限制。\n\n6.6. TERMINATED（终止状态）:线程执行完毕或异常结束。",
                CardType.INTERVIEW));
        cards.add(createCard("Context",
                "对于context,你了解多少?",
                "Context = 上下文 = 应用程序环境信息,用于访问应用资源和系统服务。有三种Context:\n\n1.Application Context:全局单例,整个应用只有一个实例,生命周期最长,从应用启动到进程结束,无主题,不能用于UI相关操作,最安全,基本不会造成内存泄漏\n\n2.Activity Context:有主题,可显示UI,关联Window，可显示Dialog、Toast等,生命周期短,跟随Activity生命周期,内存泄漏高风险,容易被长期持有\n\n 3. Service Context:无主题：不能用于UI操作,后台运行,生命周期跟随Service,有特定限制,某些操作受限,比Activity安全：但仍有泄漏风险",
                CardType.INTERVIEW));
        cards.add(createCard("Activity 的启动模式（Launch Mode）",
                "standard、singleTop、singleTask、singleInstance 这四种模式，你能简单说说它们的区别和应用场景吗？",
                "1. standard（标准模式）:每次startActivity都新建实例,应用场景：普通页面，大部分Activity用这个\n\n2. singleTop（栈顶复用）:如果目标Activity已经在栈顶，则复用实例,如果不在栈顶，则新建实例. 应用场景：防止重复打开同一页面（如扫码页）\n\n3. singleTask（栈内复用）:在整个任务栈中只保留一个实例,启动时会清除它上面的所有Activity,可指定taskAffinity到不同任务栈,应用场景：主界面、登录页\n\n4. singleInstance（单实例模式）:独占一个任务栈，且栈里只有它自己,其他Activity不能进入这个栈,应用场景：来电显示、锁屏",
                CardType.INTERVIEW));
        cards.add(createCard("Service 的两种形态",
                "如果先 bindService() 再 startService()，Service 的 onCreate() 会执行几次？",
                "只执行1次！Service 是单例的",
                CardType.INTERVIEW));
        cards.add(createCard("HTTP/HTTPS 基础",
                "1xx、2xx、3xx、4xx、5xx 各自代表什么？请举例说明常见的状态码",
                "1xx（信息类）：请求已接收，继续处理。如 100 Continue（客户端应继续发送请求体）。\n\n2xx（成功类）：请求成功处理。如 200 OK（标准成功）、201 Created（资源创建成功）、204 No Content（成功但无返回体）。\n\n3xx（重定向类）：需要进一步操作。如 301（永久重定向）、302（临时重定向）、304 Not Modified（缓存有效）。\n\n4xx（客户端错误）：请求语法错误或无法满足。如 400 Bad Request（参数错误）、401 Unauthorized（未认证）、403 Forbidden（无权限）、404 Not Found。\n\n5xx（服务器错误）：服务器处理失败。如 500 Internal Server Error（通用服务端错误）、502 Bad Gateway（网关错误）。",
                CardType.INTERVIEW));
        cards.add(createCard("HTTP 状态码详解",
                "301 和 302 重定向有什么区别？在什么场景下使用？",
                "301 Moved Permanently：永久重定向。浏览器/客户端会缓存此重定向，下次直接访问新URL。SEO权重会转移到新地址。\n\n302 Found：临时重定向。浏览器下次请求仍会访问原URL。常用于登录后临时跳转或未完成的操作。",
                CardType.INTERVIEW));
        cards.add(createCard("HTTP 请求方法",
                "GET 和 POST 的本质区别是什么？安全性、幂等性、缓存方面有什么不同？",
                "1.GET是获取资源（查询）,POST是提交数据（修改）\n\n2.GET是幂等（多次执行结果相同），POST是非幂等（可能产生副作用）\n\n3.GET的安全性比POST高\n\n3.GET可被浏览器主动缓存,POST默认不缓存（需显式设置）",
                CardType.INTERVIEW));
        cards.add(createCard("HTTP 请求方法",
                "PUT、DELETE、PATCH 这些方法在实际 RESTful API 设计中如何使用？",
                "PUT：全量更新。客户端提供完整的资源数据，服务器替换整个资源\n\nDELETE：删除指定资源。\n\nPATCH:部分更新。仅提交需要修改的字段，节省带宽。比 PUT 更常用",
                CardType.INTERVIEW));
        cards.add(createCard("HttpURLConnection vs OkHttp",
                "HttpURLConnection 有什么优缺点？OkHttp 相比它有哪些改进？",
                "",
                CardType.INTERVIEW));
        cards.add(createCard("HttpURLConnection vs OkHttp",
                "OkHttp 的连接池、拦截器机制是如何工作的？",
                "",
                CardType.INTERVIEW));
        cards.add(createCard("",
                "",
                "",
                CardType.INTERVIEW));
        return cards;
    }

    public static Map<String, List<String>> getCardCategoryMappings() {
        Map<String, List<String>> mappings = new HashMap<>();

        mappings.put("进程与线程区别", Arrays.asList("线程知识点"));
        mappings.put("Android触摸事件传递流程", Arrays.asList("线程知识点"));
        mappings.put("自定义View点击与父View拦截", Arrays.asList("线程知识点"));
        mappings.put("子线程更新UI方法", Arrays.asList("线程知识点"));
        mappings.put("为什么不能直接更新UI", Arrays.asList("线程知识点"));
        mappings.put("AsyncTask注意事项", Arrays.asList("线程知识点"));
        mappings.put("AsyncTask", Arrays.asList("线程知识点"));
        mappings.put("ThreadPoolExecutor", Arrays.asList("线程知识点"));
        mappings.put("Android 的线程间通信机制", Arrays.asList("线程知识点"));
        mappings.put("SharedPreferences线程问题", Arrays.asList("线程知识点"));
        mappings.put("后台线程网络请求方案", Arrays.asList("线程知识点"));

        mappings.put("ViewModel 核心知识点", Arrays.asList("Jetpack知识点"));
        mappings.put("Room数据库", Arrays.asList("Jetpack知识点"));
        mappings.put("LiveData", Arrays.asList("Jetpack知识点"));
        mappings.put("DataBinding", Arrays.asList("Jetpack知识点"));
        mappings.put("MVVM", Arrays.asList("Jetpack知识点"));
        mappings.put("Repository", Arrays.asList("Jetpack知识点"));
        mappings.put("WorkManager", Arrays.asList("Jetpack知识点"));
        mappings.put("Navigation Component", Arrays.asList("Jetpack知识点"));
        mappings.put("Paging Library", Arrays.asList("Jetpack知识点"));
        mappings.put("Deep Link", Arrays.asList("Jetpack知识点"));
        mappings.put("App Links ", Arrays.asList("Jetpack知识点"));
        mappings.put("Dynamic Feature Module", Arrays.asList("Jetpack知识点"));
        mappings.put("Instant App", Arrays.asList("Jetpack知识点"));

        mappings.put("Activity生命周期", Arrays.asList("四大组件"));
        mappings.put("onPause与onResume执行顺序", Arrays.asList("四大组件"));
        mappings.put("Fragment与Activity通信", Arrays.asList("四大组件"));
        mappings.put("getActivity空指针问题", Arrays.asList("四大组件"));
        mappings.put("Fragment", Arrays.asList("四大组件"));
        mappings.put("Fragment中的FragmentTransaction", Arrays.asList("四大组件"));

        mappings.put("Service启动方式区别", Arrays.asList("Service"));
        mappings.put("后台下载Service启动方式", Arrays.asList("Service"));

        mappings.put("Intent传递数据类型1", Arrays.asList("Intent"));
        mappings.put("startActivity与startActivityForResult", Arrays.asList("Intent"));

        mappings.put("Android内存泄漏", Arrays.asList("GC"));
        mappings.put("内存泄漏检测工具", Arrays.asList("GC"));
        mappings.put("onDraw中不能创建对象", Arrays.asList("GC"));
        mappings.put("四种引用类型", Arrays.asList("GC"));
        mappings.put("RecyclerView滑动卡顿优化", Arrays.asList("GC"));

        mappings.put("广播的两种类型", Arrays.asList("广播知识点"));
        mappings.put("应用内消息传递", Arrays.asList("广播知识点"));

        mappings.put("RecyclerView组件", Arrays.asList("RecyclerView"));
        mappings.put("RecyclerView组件的adapter", Arrays.asList("RecyclerView"));
        mappings.put("RecyclerView vs ListView", Arrays.asList("RecyclerView"));

        mappings.put("Android数据持久化方案", Arrays.asList("数据持久化方案"));
        mappings.put("==与equals区别", Arrays.asList("JAVA基础"));
        mappings.put("JAVA基础1",Arrays.asList("JAVA基础"));
        mappings.put("JAVA基础2",Arrays.asList("JAVA基础"));
        mappings.put("线程状态",Arrays.asList("线程知识点"));
        mappings.put("Context" ,Arrays.asList("四大组件"));
        mappings.put("Activity 的启动模式（Launch Mode）" ,Arrays.asList("四大组件"));
        mappings.put("Service 的两种形态" ,Arrays.asList("Service"));
        mappings.put("HTTP/HTTPS 基础" ,Arrays.asList("网络编程"));
        mappings.put("HTTP 状态码详解" ,Arrays.asList("网络编程"));
        mappings.put("HTTP 请求方法" ,Arrays.asList("网络编程"));

        return mappings;
    }

    private static KnowledgeCard createCard(String title, String content, String answer, CardType type) {
        KnowledgeCard card = new KnowledgeCard();
        card.setTitle(title);
        card.setContent(content);
        card.setAnswer(answer);
        card.setType(type.getCode());
        card.setMasteryLevel(1);
        return card;
    }
}
