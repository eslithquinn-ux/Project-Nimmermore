({
 name: "Dreambound", num: -92741, rating: 5,
 flags: {failroleplay:1,noreceiver:1,noentrain:1,notrace:1,failskillswap:1,cantsuppress:1},
 onTryHit(target, source, move) { if (move.ohko) { this.add("-immune",target,"[from] ability: Dreambound"); return null; } },
 onDamagePriority: -30,
 onDamage(damage,target,source,effect) {
   if(target.hp===target.maxhp && damage>=target.hp && effect?.effectType==="Move") {
     this.add("-ability",target,"Dreambound","[nimmersurvival]");
     return target.hp-1;
   }
 },
 onSetStatus(status,target,source,effect) { if(effect?.status) this.add("-immune",target,"[from] ability: Dreambound"); return false; },
 onStart(pokemon) { if(pokemon.status) pokemon.cureStatus(); },
 onTryAddVolatile(status,target) { if(["confusion","flinch","yawn"].includes(status.id)) return null; },
 onDragOutPriority: 1,
 onDragOut(pokemon) { this.add("-activate",pokemon,"ability: Dreambound"); return null; },
 onTryBoost(boost,target,source,effect) { if(source===target) return; for(const stat in boost) if(boost[stat]<0) delete boost[stat]; }
})
