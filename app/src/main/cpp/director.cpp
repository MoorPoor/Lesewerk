#include <jni.h>
#include <llama.h>
#include <string>
#include <vector>
#include <mutex>
static std::mutex lock;
static llama_model *model=nullptr;
static std::string loaded;
static bool initialized=false;
extern "C" JNIEXPORT jint JNICALL Java_de_lesewerk_reader_DirectorRuntime_classify(JNIEnv *env,jclass,jstring path,jbyteArray input,jint threads){
 std::lock_guard<std::mutex> guard(lock);
 const char *p=env->GetStringUTFChars(path,nullptr); if(!p)return -1; std::string file(p);env->ReleaseStringUTFChars(path,p);
 if(!initialized){llama_backend_init();initialized=true;}
 if(!model||loaded!=file){if(model)llama_model_free(model);model=nullptr;auto mp=llama_model_default_params();mp.n_gpu_layers=0;model=llama_model_load_from_file(file.c_str(),mp);loaded=file;}
 if(!model)return -1;
 std::string prompt(env->GetArrayLength(input),' ');env->GetByteArrayRegion(input,0,prompt.size(),reinterpret_cast<jbyte*>(prompt.data()));
 auto cp=llama_context_default_params();cp.n_ctx=1024;cp.n_batch=512;cp.n_threads=threads;cp.n_threads_batch=threads;
 auto *ctx=llama_init_from_model(model,cp);if(!ctx)return -1;
 const auto *v=llama_model_get_vocab(model);std::vector<llama_token> tokens(512);
 int n=llama_tokenize(v,prompt.data(),prompt.size(),tokens.data(),tokens.size(),false,true);int result=-1;
 if(n>0&&n<=512&&llama_decode(ctx,llama_batch_get_one(tokens.data(),n))==0){
  auto *logits=llama_get_logits_ith(ctx,-1);float best=-1e30f;
  if(logits)for(int i=0;i<8;i++){char digit='0'+i;llama_token t[4];int k=llama_tokenize(v,&digit,1,t,4,false,false);if(k==1&&logits[t[0]]>best){best=logits[t[0]];result=i;}}
 }
 llama_free(ctx);return result;
}
extern "C" JNIEXPORT void JNICALL Java_de_lesewerk_reader_DirectorRuntime_release(JNIEnv*,jclass){std::lock_guard<std::mutex> guard(lock);if(model)llama_model_free(model);model=nullptr;loaded.clear();}
extern "C" JNIEXPORT jbyteArray JNICALL Java_de_lesewerk_reader_DirectorRuntime_lexicon(JNIEnv *env,jclass,jstring path,jbyteArray input,jint threads){
 std::lock_guard<std::mutex> guard(lock);
 const char *p=env->GetStringUTFChars(path,nullptr);if(!p)return nullptr;std::string file(p);env->ReleaseStringUTFChars(path,p);
 if(!initialized){llama_backend_init();initialized=true;}
 if(!model||loaded!=file){if(model)llama_model_free(model);model=nullptr;auto mp=llama_model_default_params();mp.n_gpu_layers=0;model=llama_model_load_from_file(file.c_str(),mp);loaded=file;}
 if(!model)return nullptr;
 std::string prompt(env->GetArrayLength(input),' ');env->GetByteArrayRegion(input,0,prompt.size(),reinterpret_cast<jbyte*>(prompt.data()));
 auto cp=llama_context_default_params();cp.n_ctx=1024;cp.n_batch=512;cp.n_threads=threads;cp.n_threads_batch=threads;
 auto *ctx=llama_init_from_model(model,cp);if(!ctx)return nullptr;
 const auto *v=llama_model_get_vocab(model);std::vector<llama_token> tokens(512);int n=llama_tokenize(v,prompt.data(),prompt.size(),tokens.data(),tokens.size(),false,true);std::string result;
 if(n>0&&n<=512&&llama_decode(ctx,llama_batch_get_one(tokens.data(),n))==0){
  for(int step=0;step<64;step++){const float *logits=llama_get_logits_ith(ctx,-1);if(!logits)break;llama_token best=0;for(int i=1;i<llama_vocab_n_tokens(v);i++)if(logits[i]>logits[best])best=i;if(llama_vocab_is_eog(v,best))break;char buf[256];int k=llama_token_to_piece(v,best,buf,sizeof(buf),0,false);if(k>0)result.append(buf,k);if(llama_decode(ctx,llama_batch_get_one(&best,1))!=0)break;}
 }
 llama_free(ctx);jbyteArray out=env->NewByteArray(result.size());if(out&&!result.empty())env->SetByteArrayRegion(out,0,result.size(),reinterpret_cast<const jbyte*>(result.data()));return out;
}
