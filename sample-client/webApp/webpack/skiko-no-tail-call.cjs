const WRAPPER = /export let (\w+) = \(\.\.\.a\) => \(\1 = loadedWasm\._\["\1"\]\)\(\.\.\.a\)/g;

module.exports = function skikoNoTailCall(source) {
    let rewritten = 0;
    const result = source.replace(WRAPPER, (_, name) => {
        rewritten++;
        return `export let ${name} = (...a) => { try { return (${name} = loadedWasm._["${name}"])(...a) } catch (e) { throw e } }`;
    });
    global.__skikoNoTailCallRewritten = (global.__skikoNoTailCallRewritten || 0) + rewritten;
    return result;
};
